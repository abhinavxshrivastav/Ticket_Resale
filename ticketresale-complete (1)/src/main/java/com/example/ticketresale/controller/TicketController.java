package com.example.ticketresale.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.ticketresale.model.Ticket;
import com.example.ticketresale.model.User;
import com.example.ticketresale.repository.TicketRepository;
import com.example.ticketresale.repository.UserRepository;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private static final String UPLOAD_DIR = "uploads";

    public TicketController(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        try { Files.createDirectories(Paths.get(UPLOAD_DIR)); }
        catch (IOException e) { throw new RuntimeException("Could not create uploads dir", e); }
    }

    // ── SELLER: UPLOAD TICKET ────────────────────────────────────
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> uploadTicket(
            @RequestParam Long userId,
            @RequestParam String eventName,
            @RequestParam double originalPrice,
            @RequestParam double sellingPrice,
            @RequestParam(required = false) MultipartFile proof
    ) {
        User seller = userRepository.findById(userId).orElse(null);
        if (seller == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + userId);

        double max = originalPrice * 1.20;
        if (sellingPrice > max)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Selling price exceeds 20% margin. Max allowed: ₹" + String.format("%.0f", max));

        String fileName = null;
        if (proof != null && !proof.isEmpty()) {
            try {
                fileName = System.currentTimeMillis() + "_" + proof.getOriginalFilename();
                Files.write(Paths.get(UPLOAD_DIR).resolve(fileName), proof.getBytes());
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to save file: " + e.getMessage());
            }
        }

        Ticket t = new Ticket();
        t.setEventName(eventName);
        t.setOriginalPrice(originalPrice);
        t.setSellingPrice(sellingPrice);
        t.setSeller(seller);
        t.setStatus("PENDING");
        t.setProofFileName(fileName);
        t.setProofVerified(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketRepository.save(t));
    }

    // ── BUYER: APPROVED ──────────────────────────────────────────
    @GetMapping("/approved")
    public List<Ticket> getApproved() { return ticketRepository.findByStatus("APPROVED"); }

    // ── ADMIN: PENDING ───────────────────────────────────────────
    @GetMapping("/pending")
    public List<Ticket> getPending() { return ticketRepository.findByStatus("PENDING"); }

    // ── ADMIN: REJECTED (for stats) ──────────────────────────────
    @GetMapping("/rejected")
    public List<Ticket> getRejected() { return ticketRepository.findByStatus("REJECTED"); }

    // ── ADMIN: VERIFY PROOF ──────────────────────────────────────
    @PutMapping("/{id}/verify-proof")
    public ResponseEntity<?> verifyProof(@PathVariable Long id, @RequestParam Long adminId) {
        ResponseEntity<?> check = checkAdmin(adminId);
        if (check != null) return check;

        Ticket t = ticketRepository.findById(id).orElse(null);
        if (t == null) return notFound("Ticket", id);
        if (t.getProofFileName() == null)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No proof file attached to this ticket");

        t.setProofVerified(true);
        return ResponseEntity.ok(ticketRepository.save(t));
    }

    // ── ADMIN: APPROVE ───────────────────────────────────────────
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id, @RequestParam Long adminId) {
        ResponseEntity<?> check = checkAdmin(adminId);
        if (check != null) return check;

        Ticket t = ticketRepository.findById(id).orElse(null);
        if (t == null) return notFound("Ticket", id);
        if (!t.isProofVerified())
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Cannot approve: verify the proof first.");

        t.setStatus("APPROVED");
        return ResponseEntity.ok(ticketRepository.save(t));
    }

    // ── ADMIN: REJECT ─────────────────────────────────────────────
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id, @RequestParam Long adminId) {
        ResponseEntity<?> check = checkAdmin(adminId);
        if (check != null) return check;

        Ticket t = ticketRepository.findById(id).orElse(null);
        if (t == null) return notFound("Ticket", id);

        t.setStatus("REJECTED");
        return ResponseEntity.ok(ticketRepository.save(t));
    }

    // ── ALL (debug) ───────────────────────────────────────────────
    @GetMapping
    public List<Ticket> getAll() { return ticketRepository.findAll(); }

    // ── HELPERS ───────────────────────────────────────────────────
    private ResponseEntity<?> checkAdmin(Long adminId) {
        User admin = userRepository.findById(adminId).orElse(null);
        if (admin == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin user not found");
        if (!"ADMIN".equalsIgnoreCase(admin.getRole()))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only ADMIN users can perform this action");
        return null;
    }

    private ResponseEntity<?> notFound(String type, Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(type + " not found: " + id);
    }
}

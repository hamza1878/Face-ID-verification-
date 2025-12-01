package pack.devtask.model.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pack.devtask.model.dto.BlockDTO;
import pack.devtask.model.dto.StatsDTO;
import pack.devtask.model.service.BlockService;

import java.util.List;

@RestController
@RequestMapping("/api/blocks")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class BlockController {

    private final BlockService blockService;

    public BlockController(BlockService blockService) {
        this.blockService = blockService;
    }

    // Récupérer tous les blocs d'un utilisateur spécifique
    @GetMapping("/user/{username}")
    public ResponseEntity<List<BlockDTO>> getBlocksByUser(@PathVariable String username) {
        return ResponseEntity.ok(blockService.getBlocksByUsername(username));
    }

    @GetMapping
    public ResponseEntity<List<BlockDTO>> getAllBlocks() {
        return ResponseEntity.ok(blockService.getAllBlocks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlockDTO> getBlockById(@PathVariable Long id) {
        return ResponseEntity.ok(blockService.getBlockById(id));
    }

    @PostMapping
    public ResponseEntity<BlockDTO> createBlock(@RequestBody BlockDTO dto) {
        return ResponseEntity.ok(blockService.createBlock(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlockDTO> updateBlock(
            @PathVariable Long id,
            @RequestBody BlockDTO dto) {
        return ResponseEntity.ok(blockService.updateBlock(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlock(@PathVariable Long id) {
        blockService.deleteBlock(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/reorder")
    public ResponseEntity<List<BlockDTO>> reorderBlocks(@RequestBody List<Long> orderedIds) {
        return ResponseEntity.ok(blockService.reorderBlocks(orderedIds));
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsDTO> getStats() {
        return ResponseEntity.ok(blockService.getStats());
    }

    // Stats par utilisateur
    @GetMapping("/stats/{username}")
    public ResponseEntity<StatsDTO> getStatsByUser(@PathVariable String username) {
        return ResponseEntity.ok(blockService.getStatsByUsername(username));
    }
}
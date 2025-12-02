package pack.FaceAccess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pack.FaceAccess.dto.BlockDTO;
import pack.FaceAccess.dto.StatsDTO;
import pack.FaceAccess.entity.Block;
import pack.FaceAccess.service.BlockService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blocks")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class BlockController {

    private final BlockService blockService;

    public BlockController(BlockService blockService) {
        this.blockService = blockService;
    }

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

    @GetMapping("/Checked")
    public ResponseEntity<?> getChecked(@PathVariable String username) {
        Block block = blockService.getChecked(username);

        if (block == null) {
            return ResponseEntity.status(404).body("Aucun block trouvé pour cet utilisateur");
        }

        return ResponseEntity.ok(block);
    }
    @PostMapping("/task/{username}")
    public ResponseEntity<?> addTaskToUser(@PathVariable String username, @RequestBody BlockDTO blockDTO) {
        // Convert DTO to Entity if needed
        Block block = convertToEntity(blockDTO);
        Block created = blockService.createBlock(block, username);
        return ResponseEntity.ok(created);
    }
    private Block convertToEntity(BlockDTO dto) {
        Block block = new Block();
        block.setTitle(dto.getTitle());
        block.setDescription(dto.getDescription());
        block.setContent(dto.getContent());
        block.setPriority(dto.getPriority());
        block.setChecked(dto.getChecked());
        block.setOrderIndex(dto.getOrderIndex());
        block.setPositionOrder(dto.getPositionOrder());

        // IMPORTANT: Set the type field here!
        block.setType(dto.getType() != null ? dto.getType() : "TASK");

        return block;
    }
    @PostMapping("/task")
    public ResponseEntity<BlockDTO> addTask(@RequestBody BlockDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(blockService.createBlock(dto));
    }
    @GetMapping("/stats/{username}")
    public ResponseEntity<StatsDTO> getStatsByUser(@PathVariable String username) {
        return ResponseEntity.ok(blockService.getStatsByUsername(username));
    }


    @GetMapping("/details/{username}")
    public ResponseEntity<Map<String, Object>> getTasksWithDetails(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();

        List<BlockDTO> tasks = blockService.getBlocksByUsername(username);

        StatsDTO stats = blockService.getStatsByUsername(username);

        response.put("username", username);
        response.put("tasks", tasks);
        response.put("stats", stats);
        response.put("totalTasks", tasks.size());
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }
}
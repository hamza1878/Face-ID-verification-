package pack.FaceAccess.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pack.FaceAccess.dto.BlockDTO;
import pack.FaceAccess.dto.StatsDTO;
import pack.FaceAccess.entity.Block;
import pack.FaceAccess.repository.BlockRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BlockService {

    private final BlockRepository blockRepository;

    public BlockService(BlockRepository blockRepository) {
        this.blockRepository = blockRepository;
    }

    public List<BlockDTO> getBlocksByUsername(String username) {
        return blockRepository.findByUsername(username)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BlockDTO> getAllBlocks() {
        return blockRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BlockDTO getBlockById(Long id) {
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Block not found"));
        return convertToDTO(block);
    }

    @Transactional
    public BlockDTO createBlock(BlockDTO dto) {
        Block block = convertToEntity(dto);
        Block saved = blockRepository.save(block);
        return convertToDTO(saved);
    }
    public Block createBlock(Block block, String username) {
        if (block.getType() == null) {
            block.setType("TASK");
        }

        block.setUsername(username);
        block.setCreatedAt(LocalDateTime.now());

        return blockRepository.save(block);
    }
    @Transactional
    public BlockDTO updateBlock(Long id, BlockDTO dto) {
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Block not found"));

        block.setTitle(dto.getTitle());
        block.setDescription(dto.getDescription());
        block.setOrderIndex(dto.getOrderIndex());
        block.setUsername(dto.getUsername());
        Block updated = blockRepository.save(block);
        return convertToDTO(updated);
    }


    @Transactional
    public void deleteBlock(Long id) {
        blockRepository.deleteById(id);
    }

    @Transactional
    public List<BlockDTO> reorderBlocks(List<Long> orderedIds) {
        for (int i = 0; i < orderedIds.size(); i++) {
            Long blockId = orderedIds.get(i);
            Block block = blockRepository.findById(blockId)
                    .orElseThrow(() -> new RuntimeException("Block not found"));
            block.setOrderIndex(i);
            blockRepository.save(block);
        }
        return getAllBlocks();
    }

    public StatsDTO getStats() {
        StatsDTO stats = new StatsDTO();
        stats.setTotalBlocks(blockRepository.count());

        return stats;
    }

    public Block getChecked(String username) {
        return blockRepository.findFirstByUsernameAndCheckedTrue(username)
                .orElse(null);
    }
    public StatsDTO getStatsByUsername(String username) {
        StatsDTO stats = new StatsDTO();
        stats.setTotalBlocks(blockRepository.countByUsername(username));
        return stats;
    }

    private BlockDTO convertToDTO(Block block) {
        BlockDTO dto = new BlockDTO();
        dto.setId(block.getId());
        dto.setTitle(block.getTitle());
        dto.setDescription(block.getDescription());
        dto.setOrderIndex(block.getOrderIndex());
        dto.setUsername(block.getUsername());
        dto.setContent(block.getContent());
        dto.setId(block.getId());
        dto.setType(block.getType());





        dto.setCreatedAt(block.getCreatedAt());
        dto.setPositionOrder(block.getPositionOrder());
        dto.setPriority(block.getPriority());
        dto.setChecked(block.getChecked());

        dto.setTags(block.getTags());
        return dto;
    }

    private Block convertToEntity(BlockDTO dto) {
        Block block = new Block();
        block.setTitle(dto.getTitle());
        block.setDescription(dto.getDescription());
        block.setOrderIndex(dto.getOrderIndex());
        block.setUsername(dto.getUsername());
        return block;
    }
}
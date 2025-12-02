package pack.FaceAccess.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pack.FaceAccess.dto.BlockDTO;
import pack.FaceAccess.entity.Block;

import java.util.List;
import java.util.Optional;

public interface BlockRepository extends JpaRepository<Block, Long> {
    List<Block> findByUsername(String username);
    Long countByUsername(String username);
    Optional<Block> findFirstByUsernameAndCheckedTrue(String username);

}
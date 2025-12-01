package pack.devtask.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pack.devtask.model.model.Block;

import java.util.List;

public interface BlockRepository extends JpaRepository<Block, Long> {
    List<Block> findByUsername(String username);
    Long countByUsername(String username);
}
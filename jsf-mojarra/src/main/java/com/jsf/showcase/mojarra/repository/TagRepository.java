package com.jsf.showcase.mojarra.repository;

import com.jsf.showcase.mojarra.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    Tag findByName(String name);

    List<Tag> findByNameContainingIgnoreCase(String name);

    List<Tag> findAllByOrderByNameAsc();
}
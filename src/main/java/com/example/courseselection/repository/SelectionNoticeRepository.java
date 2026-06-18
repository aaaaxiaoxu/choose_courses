package com.example.courseselection.repository;

import com.example.courseselection.domain.SelectionNotice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SelectionNoticeRepository extends JpaRepository<SelectionNotice, Long> {

    List<SelectionNotice> findAllByOrderByPublishedAtDesc();

    List<SelectionNotice> findByActiveTrueOrderByPublishedAtDesc();
}

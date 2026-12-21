package com.vinaykumarkare.orderevent.repository;
import com.vinaykumarkare.orderevent.domain.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {}

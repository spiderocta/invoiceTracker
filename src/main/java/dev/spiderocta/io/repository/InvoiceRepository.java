package dev.spiderocta.io.repository;

import dev.spiderocta.io.entity.InvoiceEntity;
import dev.spiderocta.io.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends PagingAndSortingRepository<InvoiceEntity, Long> , CrudRepository<InvoiceEntity, Long> {
    InvoiceEntity findByInvoiceNumber(String invoiceNumber);
    List<InvoiceEntity> findByUser(UserEntity user);
    Page<InvoiceEntity> findByUser(UserEntity user, Pageable pageable);
}
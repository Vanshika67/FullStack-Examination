package com.storeforge.mystore.repository;

import com.storeforge.mystore.model.CustomerOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByUserIdOrderByIdDesc(Long userId);
}

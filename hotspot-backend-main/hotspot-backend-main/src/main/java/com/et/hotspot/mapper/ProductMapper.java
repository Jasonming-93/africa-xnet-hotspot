package com.et.hotspot.mapper;

import com.et.hotspot.entity.Product;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ProductMapper {

    List<Product> getDisplayProduct();

    List<Product> getAllProduct();

    Product getProductById(Integer id);
}

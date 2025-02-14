package com.example.demo.controller;

import com.example.demo.dto.ProductDTO;
import com.example.demo.service.definition.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;

@RestController
@RequestMapping("/product")
public class ProductController {
    private final ProductService productService;
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/insert")
    public ResponseEntity<ProductDTO> insert(@RequestBody @Valid ProductDTO dto) {
        return ResponseEntity.ok().body(productService.insertProduct(dto));
    }
    @GetMapping("/pagination/{offset}/{pageSize}")
    public ResponseEntity<Page<ProductDTO>> getAllProducts(@PathVariable int offset, @PathVariable int pageSize) throws Exception {
        return ResponseEntity.ok().body(productService.getAllProducts(offset,pageSize));
    }
    @GetMapping("/search")
    public ResponseEntity<ProductDTO> getProductById(@RequestParam long id) throws Exception {
        return ResponseEntity.ok().body(productService.getProductById(id));
    }
    @DeleteMapping("/delete")
    public ResponseEntity<ProductDTO> deleteProduct(@RequestParam long id) throws Exception {
        return ResponseEntity.ok().body(productService.deleteProduct(id));
    }
    @PutMapping("/update")
    public ResponseEntity<ProductDTO> updateProduct(@RequestBody ProductDTO dto) throws Exception {
        return ResponseEntity.ok().body(productService.updateProduct(dto));
    }




}

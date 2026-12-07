package org.acme.Service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.acme.Clients.DummyJsonClient;
import org.acme.DTOs.DummyJsonResponseDTO;
import org.acme.DTOs.ProductDTO;
import org.acme.Models.Product;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class ProductService {

    private static final Logger LOG = Logger.getLogger(ProductService.class);

    @Inject
    @RestClient
    DummyJsonClient dummyJsonClient;

    @Transactional
    public Product createProduct(ProductDTO dto) {
        Product newProduct = new Product(dto);
        newProduct.persist();
        return newProduct;
    }

    @Transactional
    @Timeout(5000)
    @Retry(maxRetries = 2, delay = 500)
    @Fallback(fallbackMethod = "syncProductsFallback")
    public List<Product> syncProducts() {
        LOG.info("Starting product sync from DummyJSON");
        DummyJsonResponseDTO response = dummyJsonClient.getProducts();
        if (response == null || response.products == null) {
            return Collections.emptyList();
        }

        List<Product> imported = new ArrayList<>();
        for (ProductDTO dto : response.products) {
            Product existing = Product.find("externalId", dto.id).firstResult();
            if (existing == null) {
                Product product = new Product(dto);
                product.persist();
                imported.add(product);
            }
        }
        LOG.infof("Synced %d new products from DummyJSON", imported.size());
        return imported;
    }

    public List<Product> syncProductsFallback() {
        LOG.warn("DummyJSON unavailable; executing fallback for syncProducts");
        return Collections.emptyList();
    }

    public List<Product> listAll() {
        return Product.listAll();
    }

    public Product findById(Long id) {
        return findExistingProduct(id);
    }

    @Transactional
    public Product decreaseStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Quantidade deve ser maior que zero");
        }
        Product product = findExistingProduct(id);
        if (product.stock < quantity) {
            throw new BadRequestException("Estoque insuficiente");
        }
        product.stock -= quantity;
        return product;
    }

    @Transactional
    public Product increaseStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Quantidade deve ser maior que zero");
        }
        Product product = findExistingProduct(id);
        product.stock += quantity;
        return product;
    }

    private Product findExistingProduct(Long id) {
        Product product = Product.findById(id);
        if (product == null) {
            throw new NotFoundException("Produto não encontrado");
        }
        return product;
    }
}

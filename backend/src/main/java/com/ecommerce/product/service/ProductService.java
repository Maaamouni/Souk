package com.ecommerce.product.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderItemRepository;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.ProductRepository;

@Service
@Transactional(readOnly = true)
public class ProductService {

	public static final int MAX_PRODUCTS = 6;

	private final ProductRepository productRepository;
	private final OrderItemRepository orderItemRepository;

	public ProductService(ProductRepository productRepository, OrderItemRepository orderItemRepository) {
		this.productRepository = productRepository;
		this.orderItemRepository = orderItemRepository;
	}

	public List<ProductResponse> getActiveProducts() {
		return productRepository.findByActiveTrueOrderByIdAsc().stream().map(ProductMapper::toResponse).toList();
	}

	public ProductResponse getActiveProduct(Long id) {
		return productRepository.findByIdAndActiveTrue(id).map(ProductMapper::toResponse)
				.orElseThrow(ProductService::notFound);
	}

	public List<ProductResponse> getAllProducts() {
		return productRepository.findAllByOrderByIdAsc().stream().map(ProductMapper::toResponse).toList();
	}

	/** La limite compte tous les produits, y compris les inactifs. */
	@Transactional
	public ProductResponse create(ProductRequest request) {
		productRepository.lockProductCreation();
		if (productRepository.count() >= MAX_PRODUCTS) {
			throw new ConflictException("PRODUCT_LIMIT_REACHED",
					"La boutique contient déjà " + MAX_PRODUCTS + " produits, le maximum autorisé.");
		}
		return ProductMapper.toResponse(productRepository.save(ProductMapper.toEntity(request)));
	}

	@Transactional
	public ProductResponse update(Long id, ProductRequest request) {
		Product product = findForUpdate(id);
		ProductMapper.updateEntity(product, request);
		return ProductMapper.toResponse(product);
	}

	@Transactional
	public ProductResponse setActive(Long id, boolean active) {
		Product product = findForUpdate(id);
		product.setActive(active);
		return ProductMapper.toResponse(product);
	}

	@Transactional
	public ProductResponse setStock(Long id, int stockQuantity) {
		Product product = findForUpdate(id);
		product.setStockQuantity(stockQuantity);
		return ProductMapper.toResponse(product);
	}

	/** Les commandes terminées gardent leurs snapshots ; une commande en cours bloque la suppression. */
	@Transactional
	public void delete(Long id) {
		Product product = findForUpdate(id);
		if (orderItemRepository.existsByProductIdAndOrderStatusIn(id, OrderStatus.IN_PROGRESS_STATUSES)) {
			throw new ConflictException("PRODUCT_IN_USE",
					"Ce produit figure dans une commande en cours. Désactivez-le plutôt.");
		}
		productRepository.delete(product);
	}

	private Product findForUpdate(Long id) {
		return productRepository.findAllForUpdate(List.of(id)).stream().findFirst().orElseThrow(ProductService::notFound);
	}

	private static NotFoundException notFound() {
		return new NotFoundException("Produit introuvable.");
	}
}

package com.retail.service;

import com.retail.exception.CategoryNotFoundException;
import com.retail.exception.DuplicateCategoryException;
import com.retail.exception.DuplicateSkuException;
import com.retail.exception.InsufficientStockException;
import com.retail.exception.ProductNotFoundException;
import com.retail.model.Category;
import com.retail.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InventoryServiceTest {
    private InMemoryProductRepository products;
    private InMemoryCategoryRepository categories;
    private InventoryService service;

    @BeforeEach
    void setup() {
        products = new InMemoryProductRepository();
        categories = new InMemoryCategoryRepository();
        service = new InventoryService(products, categories);
    }

    // ---------- helpers ----------

    private Product product(String sku, int quantity, int minQuantity, double price) {
        return new Product(sku, "Name of " + sku, quantity, minQuantity, price, 1);
    }

    private Product stored(String sku) {
        return products.findBySku(sku).orElseThrow();
    }

    // ---------- restock ----------

    @Test
    void restockIncreasesQuantity() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.restock("TST-1", 3);

        assertEquals(8, stored("TST-1").getQuantity());
    }

    @Test
    void restockAcceptsLowerCaseAndSpacesInSku() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.restock("  tst-1 ", 2);

        assertEquals(7, stored("TST-1").getQuantity());
    }

    @Test
    void restockUnknownSkuThrowsProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> service.restock("NOPE-1", 1));
    }

    @Test
    void restockNullOrBlankSkuThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.restock(null, 1));
        assertThrows(IllegalArgumentException.class, () -> service.restock("   ", 1));
    }

    @Test
    void restockZeroOrNegativeAmountThrowsAndKeepsQuantity() {
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(IllegalArgumentException.class, () -> service.restock("TST-1", 0));
        assertThrows(IllegalArgumentException.class, () -> service.restock("TST-1", -2));
        assertEquals(5, stored("TST-1").getQuantity());
    }

    // ---------- sell ----------

    @Test
    void sellDecreasesQuantity() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.sell("TST-1", 2);

        assertEquals(3, stored("TST-1").getQuantity());
    }

    @Test
    void sellEntireStockLeavesZero() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.sell("TST-1", 5);

        assertEquals(0, stored("TST-1").getQuantity());
    }

    @Test
    void sellMoreThanStockThrowsInsufficientStockAndKeepsQuantity() {
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(InsufficientStockException.class, () -> service.sell("TST-1", 6));
        assertEquals(5, stored("TST-1").getQuantity());
    }

    @Test
    void sellUnknownSkuThrowsProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> service.sell("NOPE-1", 1));
    }

    @Test
    void sellNullOrBlankSkuThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.sell(null, 1));
        assertThrows(IllegalArgumentException.class, () -> service.sell("", 1));
    }

    @Test
    void sellZeroOrNegativeAmountThrowsAndKeepsQuantity() {
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(IllegalArgumentException.class, () -> service.sell("TST-1", 0));
        assertThrows(IllegalArgumentException.class, () -> service.sell("TST-1", -1));
        assertEquals(5, stored("TST-1").getQuantity());
    }

    // ---------- not found and insufficient stock are different types ----------

    @Test
    void notFoundAndInsufficientStockAreDifferentExceptionTypes() {
        products.add(product("TST-1", 1, 0, 10.0));

        Exception notFound = assertThrows(RuntimeException.class, () -> service.sell("NOPE-1", 1));
        Exception notEnough = assertThrows(RuntimeException.class, () -> service.sell("TST-1", 5));

        assertEquals(ProductNotFoundException.class, notFound.getClass());
        assertEquals(InsufficientStockException.class, notEnough.getClass());
    }

    // ---------- findAll / findLowStock ----------

    @Test
    void findAllReturnsEveryProduct() {
        products.add(product("TST-1", 5, 1, 10.0));
        products.add(product("TST-2", 5, 1, 10.0));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void findAllIsEmptyWhenThereAreNoProducts() {
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void findLowStockReturnsOnlyProductsAtOrBelowMinimum() {
        products.add(product("LOW-1", 1, 3, 10.0));    // below minimum
        products.add(product("EQL-1", 3, 3, 10.0));    // exactly at minimum
        products.add(product("OK-1", 10, 3, 10.0));    // plenty of stock

        List<Product> low = service.findLowStock();

        assertEquals(2, low.size());
        assertTrue(low.stream().anyMatch(p -> p.getSku().equals("LOW-1")));
        assertTrue(low.stream().anyMatch(p -> p.getSku().equals("EQL-1")));
    }

    @Test
    void findLowStockIsEmptyWhenAllProductsHaveEnoughStock() {
        products.add(product("OK-1", 10, 3, 10.0));

        assertTrue(service.findLowStock().isEmpty());
    }

    // ---------- addProduct ----------

    @Test
    void addProductSavesProductWhenSkuIsNewAndCategoryExists() {
        categories.add(new Category(1, "Laptops"));

        service.addProduct(product("TST-1", 5, 1, 10.0));

        assertEquals(1, products.findAll().size());
    }

    @Test
    void addProductWithExistingSkuThrowsDuplicateSkuAndAddsNothing() {
        categories.add(new Category(1, "Laptops"));
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(DuplicateSkuException.class, () -> service.addProduct(product("TST-1", 9, 1, 20.0)));
        assertEquals(1, products.findAll().size());
    }

    @Test
    void addProductDuplicateSkuIsDetectedIgnoringCaseAndSpaces() {
        categories.add(new Category(1, "Laptops"));
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(DuplicateSkuException.class, () -> service.addProduct(product("  tst-1 ", 9, 1, 20.0)));
    }

    @Test
    void addProductWithUnknownCategoryThrowsCategoryNotFoundAndAddsNothing() {
        categories.add(new Category(1, "Laptops"));

        Product inUnknownCategory = new Product("TST-1", "Test", 5, 1, 10.0, 99);

        assertThrows(CategoryNotFoundException.class, () -> service.addProduct(inUnknownCategory));
        assertTrue(products.findAll().isEmpty());
    }

    // ---------- addCategory ----------

    @Test
    void addCategorySavesNewName() {
        service.addCategory("Gaming");

        assertEquals(1, service.findAllCategories().size());
        assertEquals("Gaming", service.findAllCategories().get(0).getName());
    }

    @Test
    void addCategoryDuplicateNameIsRejectedIgnoringCase() {
        service.addCategory("Laptops");

        assertThrows(DuplicateCategoryException.class, () -> service.addCategory("laptops"));
        assertThrows(DuplicateCategoryException.class, () -> service.addCategory("LAPTOPS"));
        assertEquals(1, service.findAllCategories().size());
    }

    @Test
    void addCategoryDuplicateNameIsRejectedIgnoringSpaces() {
        service.addCategory("Laptops");

        assertThrows(DuplicateCategoryException.class, () -> service.addCategory("   LAPTOPS "));
        assertEquals(1, service.findAllCategories().size());
    }

    @Test
    void addCategoryNullOrBlankNameThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.addCategory(null));
        assertThrows(IllegalArgumentException.class, () -> service.addCategory("   "));
        assertTrue(service.findAllCategories().isEmpty());
    }

    // ---------- findAllCategories ----------

    @Test
    void findAllCategoriesIsEmptyAtStart() {
        assertTrue(service.findAllCategories().isEmpty());
    }

    // ---------- removeProduct ----------

    @Test
    void removeProductDeletesIt() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.removeProduct("TST-1");

        assertTrue(products.findAll().isEmpty());
    }

    @Test
    void removeProductWorksWithLowerCaseAndSpacesInSku() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.removeProduct("  tst-1 ");

        assertTrue(products.findAll().isEmpty());
    }

    @Test
    void removeProductUnknownSkuThrowsProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> service.removeProduct("NOPE-1"));
    }

    @Test
    void removeProductNullOrBlankSkuThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.removeProduct(null));
        assertThrows(IllegalArgumentException.class, () -> service.removeProduct("  "));
    }

    // ---------- setMinQuantity ----------

    @Test
    void setMinQuantityUpdatesOnlyTheMinimum() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.setMinQuantity("tst-1", 7);

        Product p = stored("TST-1");
        assertEquals(7, p.getMinQuantity());
        assertEquals(5, p.getQuantity());
        assertEquals(10.0, p.getPrice(), 0.001);
    }

    @Test
    void setMinQuantityNegativeThrowsAndKeepsOldValue() {
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(IllegalArgumentException.class, () -> service.setMinQuantity("TST-1", -1));
        assertEquals(1, stored("TST-1").getMinQuantity());
    }

    @Test
    void setMinQuantityUnknownSkuThrowsProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> service.setMinQuantity("NOPE-1", 2));
    }

    @Test
    void setMinQuantityNullOrBlankSkuThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.setMinQuantity(null, 2));
        assertThrows(IllegalArgumentException.class, () -> service.setMinQuantity(" ", 2));
    }

    // ---------- setPrice ----------

    @Test
    void setPriceUpdatesOnlyThePrice() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.setPrice("tst-1", 15.5);

        Product p = stored("TST-1");
        assertEquals(15.5, p.getPrice(), 0.001);
        assertEquals(5, p.getQuantity());
        assertEquals(1, p.getMinQuantity());
    }

    @Test
    void setPriceZeroIsAllowed() {
        products.add(product("TST-1", 5, 1, 10.0));

        service.setPrice("TST-1", 0);

        assertEquals(0.0, stored("TST-1").getPrice(), 0.001);
    }

    @Test
    void setPriceNegativeThrowsAndKeepsOldPrice() {
        products.add(product("TST-1", 5, 1, 10.0));

        assertThrows(IllegalArgumentException.class, () -> service.setPrice("TST-1", -1));
        assertEquals(10.0, stored("TST-1").getPrice(), 0.001);
    }

    @Test
    void setPriceUnknownSkuThrowsProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> service.setPrice("NOPE-1", 5));
    }

    @Test
    void setPriceNullOrBlankSkuThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.setPrice(null, 5));
        assertThrows(IllegalArgumentException.class, () -> service.setPrice("", 5));
    }

    // ---------- totalStockValue ----------

    @Test
    void totalStockValueIsZeroWhenThereAreNoProducts() {
        assertEquals(0.0, service.totalStockValue(), 0.001);
    }

    @Test
    void totalStockValueMultipliesQuantityByPrice() {
        products.add(product("TST-1", 3, 1, 10.0));

        assertEquals(30.0, service.totalStockValue(), 0.001);
    }

    @Test
    void totalStockValueAddsUpSeveralProducts() {
        products.add(product("TST-1", 3, 1, 10.0));    // 30.0
        products.add(product("TST-2", 2, 1, 12.5));    // 25.0

        assertEquals(55.0, service.totalStockValue(), 0.001);
    }

    @Test
    void totalStockValueIgnoresProductsWithZeroQuantity() {
        products.add(product("TST-1", 3, 1, 10.0));
        products.add(product("TST-2", 0, 1, 999.0));

        assertEquals(30.0, service.totalStockValue(), 0.001);
    }
}

package edu.kettering.buildTestLab;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class OrderPricingTest {

    private final OrderPricing pricing = new OrderPricing();


    @Test
    void emptyCartReturnsZero() {
        int total = pricing.totalCents(List.of());
        assertEquals(0, total);
    }

    @Test
    void singleItemReturnsLineTotal() {
        List<OrderPricing.LineItem> items = List.of(
                new OrderPricing.LineItem("MOUSE", 2, 2500)
        );

        int total = pricing.totalCents(items);

        assertEquals(5000, total);
    }



    @Test
    void subtotalAtOrAboveFreeShippingGetsFreeShipping() {
        // Subtotal = 5000 exactly
        List<OrderPricing.LineItem> items = List.of(
                new OrderPricing.LineItem("LAPTOP", 1, 5000)
        );

        int total = pricing.totalCents(items);

        assertEquals(5000, total);
    }

    
    // -------------------- Boundary / edge cases --------------------

    @Test
    void subtotalJustBelowFreeShippingGetsShippingCharge() {
        // Subtotal = 4999 just below free shipping threshold
        List<OrderPricing.LineItem> items = List.of(
                new OrderPricing.LineItem("LAPTOP", 1, 4999)
        );

        int total = pricing.totalCents(items);

        assertEquals(4999 + OrderPricing.SHIPPING_CENTS, total);
    }

    @Test
    void bulkQuantityJustBelowThresholdGetsNoBulkBonus() {
        // Total quantity = 9 just below bulk threshold
        List<OrderPricing.LineItem> items = List.of(
                new OrderPricing.LineItem("PEN", 9, 100)
        );

        int total = pricing.totalCents(items);

        assertEquals(900 + OrderPricing.SHIPPING_CENTS, total);
    }

    @Test
    void bulkQuantityAtThresholdGetsBulkBonus() {
        // Total quantity = 10 at bulk threshold
        List<OrderPricing.LineItem> items = List.of(
                new OrderPricing.LineItem("PEN", 10, 100)
        );

        int total = pricing.totalCents(items);

        assertEquals(1000 + OrderPricing.SHIPPING_CENTS - OrderPricing.BULK_BONUS_CENTS, total);
    }
    // -------------------- Validation tests --------------------

    @Test
    void nullItemListThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> pricing.totalCents(null));
    }

    
    @Test
    void nullItemInListThrowsException() {
        List<OrderPricing.LineItem> items = Arrays.asList(
                new OrderPricing.LineItem("PEN", 1, 100),
                null
        );
        assertThrows(NullPointerException.class,
                () -> pricing.totalCents(items));
    }
    
}


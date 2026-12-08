package utils;

public class jsonPath {

    public static double getDoubleValue(String json, String path) {
        double value = 0;
        String[] keys = path.split("\\.");
        for (String key : keys) {
            if (json.contains(key)) {
                int startIndex = json.indexOf(key) + key.length() + 2; // +2 for the ": "
                int endIndex = json.indexOf(",", startIndex);
                if (endIndex == -1) {
                    endIndex = json.indexOf("}", startIndex);
                }
                String valueStr = json.substring(startIndex, endIndex).trim();
                value = Double.parseDouble(valueStr);
            }
        }
        return value;
    }

    public static String getStringValue(String json, String path) {
        String value = "";
        String[] keys = path.split("\\.");
        for (String key : keys) {
            if (json.contains(key)) {
                int startIndex = json.indexOf(key) + key.length() + 2; // +2 for the ": "
                int endIndex = json.indexOf(",", startIndex);
                if (endIndex == -1) {
                    endIndex = json.indexOf("}", startIndex);
                }
                value = json.substring(startIndex, endIndex).trim();
            }
        }
        return value;
    }

    public static void main(String[] args) {
        String json = "{\"uniqueTransID\":\"UT2504CF1505MJ131644\",\"searchDateTime\":\"2025-04-15T17:13:17.481\",\"searchDuration\":1800.0,\"itemCodeRef\":\"VVQyNTA0Q0YxNTA1TUoxMzE2NDR8U1hScGJsODJJek5sTkRVNU5ERTFMVFV4WVRZdE5HVXhPQzFpWW1FeExUWmhPRFJrTWpWbU1EVm1OM3d4ZkRJak1TTXdJekE9fDF8NjM4ODAzMzM5OTY1MjM2NDA5JHpB\",\"tripTypeId\":1,\"supplierId\":1,\"couponCode\":\"NEWCAMP\",\"couponDiscountRate\":15.0,\"couponMaximumDiscountAmount\":1432.0,\"totalCouponAmount\":1432.0,\"specialCouponDiscountRate\":0.0,\"specialCouponMaximumDiscountAmount\":0.0,\"totalSpecialCouponAmount\":0.0,\"finalTotalPrice\":13116.0,\"finalTotalPriceWithCoupon\":11684.0,\"finalBasePrice\":9691.0,\"finalTaxPrice\":3425.0,\"travelInsuranceAmount\":0.0,\"convenienceChargeType\":\"\\u0000\",\"convenienceChargeValue\":0.0,\"convenienceChargeAmount\":0.0,\"aitFeesType\":null,\"aitFeesValue\":null,\"totalAITFeesAmount\":0.0,\"isDynamicDiscountApplied\":false,\"isDynamicDiscountAvailable\":false,\"dynamicDiscountRate\":0.0,\"dynamicMaximumDiscountAmount\":0.0,\"dynamicDiscountAmount\":0.0,\"dynamicDiscountCode\":null,\"dynamicDiscountDescription\":null,\"dynamicDiscountExternalLink\":null,\"dynamicDiscountResourcePath\":null,\"totalPrice\":13116.0,\"basePrice\":9691.0,\"totalFees\":null,\"taxes\":3425.0,\"foreignCurrencyTotalPrice\":null,\"foreignCurrencyBasePrice\":null,\"foreignCurrencyTaxes\":null,\"foreignCurrencyCode\":null,\"foreignCurrencyExchangeRate\":null,\"marketingCarrierName\":\"US Bangla Airlines\",\"marketingCarrierCode\":\"BS\",\"refundable\":true,\"isAutoTicket\":false,\"isPromoCode\":false,\"directions\":[[{\"originAirportCode\":\"DAC\",\"destinationAirportCode\":\"CGP\",\"originAirportName\":\"Hazrat Shahjalal International Airport\",\"destinationAirportName\":\"Shah Amanat International Airport\",\"stops\":0,\"availableSeats\":5,\"totalFlightDuration\":\"55m\",\"layoverTimes\":[],\"segments\":[{\"segmentCodeRef\":\"SXRpbl82fEVET01PfC0zOTkyMw==\",\"originAirportCode\":\"DAC\",\"destinationAirportCode\":\"CGP\",\"originAirportName\":\"Hazrat Shahjalal International Airport\",\"destinationAirportName\":\"Shah Amanat International Airport\",\"incompleteLayoverCode\":null,\"incompleteLayoverName\":null,\"departureTime\":\"2025-06-14T19:45:00\",\"arrivalTime\":\"2025-06-14T20:40:00\",\"operatingCarrierName\":\"US Bangla Airlines\",\"operatingCarrierCode\":\"BS\",\"cabinClass\":\"Economy\",\"rbd\":\"E\",\"isPreviousStopTechStop\":false,\"aircraftModel\":\"ATR 72 - 600\",\"flightDuration\":\"55m\",\"flightNumber\":\"119\",\"originTerminal\":\"D\",\"destinationTerminal\":null,\"group\":1,\"fareBasisCode\":\"EDOMO\",\"bookingCount\":null,\"baggages\":[{\"checkInUnit\":\"Kg\",\"checkInAmount\":\"7\",\"dimension\":null,\"cargoUnit\":\"Kg\",\"cargoAmount\":20.0,\"passengerTypeCode\":\"ADT\"},{\"checkInUnit\":\"Kg\",\"checkInAmount\":\"7\",\"dimension\":null,\"cargoUnit\":\"Kg\",\"cargoAmount\":20.0,\"passengerTypeCode\":\"CHD\"}]}]}]],\"passengerFares\":{\"adt\":{\"discountPrice\":0.0,\"ait\":0.0,\"totalPrice\":4699.0,\"basePrice\":3524.0,\"fees\":0.0,\"taxes\":1175.0,\"foreignCurrencyTotalPrice\":null,\"foreignCurrencyBasePrice\":null,\"foreignCurrencyTaxes\":null,\"serviceCharge\":0.0,\"baseSellingPrice\":3524.0,\"taxSellingPrice\":1175.0,\"grossSellingPrice\":4699.0,\"taxesBreakdown\":[{\"category\":\"BD\",\"amount\":25.0},{\"category\":\"OW\",\"amount\":700.0},{\"category\":\"P7\",\"amount\":100.0},{\"category\":\"UT\",\"amount\":200.0},{\"category\":\"E5\",\"amount\":30.0},{\"category\":\"YQ\",\"amount\":50.0},{\"category\":\"P8\",\"amount\":70.0}]},\"cnn\":null,\"inf\":null,\"ins\":null,\"chd\":{\"discountPrice\":0.0,\"ait\":0.0,\"totalPrice\":3718.0,\"basePrice\":2643.0,\"fees\":0.0,\"taxes\":1075.0,\"foreignCurrencyTotalPrice\":null,\"foreignCurrencyBasePrice\":null,\"foreignCurrencyTaxes\":null,\"serviceCharge\":0.0,\"baseSellingPrice\":2643.0,\"taxSellingPrice\":1075.0,\"grossSellingPrice\":3718.0,\"taxesBreakdown\":[{\"category\":\"BD\",\"amount\":25.0},{\"category\":\"OW\",\"amount\":700.0},{\"category\":\"P7\",\"amount\":100.0},{\"category\":\"E5\",\"amount\":30.0},{\"category\":\"YQ\",\"amount\":50.0},{\"category\":\"UT\",\"amount\":100.0},{\"category\":\"P8\",\"amount\":70.0}]}},\"passengerCounts\":{\"adt\":2,\"chd\":1,\"cnn\":0,\"inf\":0,\"ins\":0},\"bookable\":true,\"avlSrc\":\"#0464be\",\"flightTypeId\":1}";
        System.out.println(getStringValue(json, "$.couponCode"));

    }

}

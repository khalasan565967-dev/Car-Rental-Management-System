package Algorithm;

import Model.CarManager;
import Model.CustomerManager;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central Data Structures & Algorithms (DSA) utility class for the Car Rental System.
 *
 * Included Algorithms & Data Structures:
 * 1. Bubble Sort (by ID)               - O(n^2) sorting by integer ID (Ascending / Descending)
 * 2. Bubble Sort (by Date)             - O(n^2) chronological sorting by Date / Timestamp
 * 3. Bubble Sort (Closest to Return)   - O(n^2) prioritizing Active rentals nearest to return date
 * 4. Bubble Sort (by Double)           - O(n^2) sorting by price / daily rate (Cheapest <-> Expensive)
 * 5. Binary Search                     - O(log n) lookup by ID on sorted lists
 * 6. Linear Search                     - O(n) case-insensitive multi-column keyword search
 * 7. Hash Map Index                    - O(1) average lookup mapping entity IDs to Model objects
 */
public final class RentalAlgorithms {

    private RentalAlgorithms() {
        // Utility class
    }

    // =========================================================================
    // 1. BUBBLE SORT — O(n^2) Sort by Integer ID
    // =========================================================================

    public static List<Object[]> bubbleSortById(List<Object[]> rows, int idCol, boolean ascending) {
        if (rows == null) {
            return new ArrayList<>();
        }

        int n = rows.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                int idA = ((Number) rows.get(j)[idCol]).intValue();
                int idB = ((Number) rows.get(j + 1)[idCol]).intValue();

                boolean shouldSwap = ascending ? (idA > idB) : (idA < idB);
                if (shouldSwap) {
                    Object[] temp = rows.get(j);
                    rows.set(j, rows.get(j + 1));
                    rows.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return rows;
    }

    // =========================================================================
    // 2. BUBBLE SORT — O(n^2) Chronological Sort by Date / Timestamp
    // =========================================================================

    public static List<Object[]> bubbleSortByDate(List<Object[]> rows, int dateCol, boolean ascending) {
        if (rows == null) {
            return new ArrayList<>();
        }

        int n = rows.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                long timeA = toEpochMillis(rows.get(j)[dateCol]);
                long timeB = toEpochMillis(rows.get(j + 1)[dateCol]);

                boolean shouldSwap = ascending ? (timeA > timeB) : (timeA < timeB);
                if (shouldSwap) {
                    Object[] temp = rows.get(j);
                    rows.set(j, rows.get(j + 1));
                    rows.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return rows;
    }

    // =========================================================================
    // 3. BUBBLE SORT — O(n^2) Closest to Return Date (Active Rentals First)
    // =========================================================================

    /**
     * Sorts rentals using Bubble Sort so Active rentals with the earliest (closest)
     * return date appear at the top.
     */
    public static List<Object[]> bubbleSortClosestToReturn(List<Object[]> rows,
                                                           int returnDateCol,
                                                           int statusCol) {
        if (rows == null) {
            return new ArrayList<>();
        }

        int n = rows.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                Object[] rowA = rows.get(j);
                Object[] rowB = rows.get(j + 1);

                if (shouldSwapForClosestReturn(rowA, rowB, returnDateCol, statusCol)) {
                    rows.set(j, rowB);
                    rows.set(j + 1, rowA);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return rows;
    }

    private static boolean shouldSwapForClosestReturn(Object[] rowA, Object[] rowB,
                                                      int returnDateCol, int statusCol) {
        boolean activeA = "Active".equalsIgnoreCase(String.valueOf(rowA[statusCol]));
        boolean activeB = "Active".equalsIgnoreCase(String.valueOf(rowB[statusCol]));

        // Keep Active rentals above Completed rentals
        if (activeA && !activeB) {
            return false;
        }
        if (!activeA && activeB) {
            return true;
        }

        // Between two rentals with the same status, the earlier return date comes first
        long returnTimeA = toEpochMillis(rowA[returnDateCol]);
        long returnTimeB = toEpochMillis(rowB[returnDateCol]);
        return returnTimeA > returnTimeB;
    }

    // =========================================================================
    // 4. BUBBLE SORT — O(n^2) Sort by Double Price / Amount
    // =========================================================================

    /**
     * Sorts rows in-place using Bubble Sort on a numeric double column.
     *
     * @param ascending true = Cheapest to Expensive, false = Expensive to Cheapest
     */
    public static List<Object[]> bubbleSortByDouble(List<Object[]> rows,
                                                    int doubleCol,
                                                    boolean ascending) {
        if (rows == null) {
            return new ArrayList<>();
        }

        int n = rows.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                double valA = ((Number) rows.get(j)[doubleCol]).doubleValue();
                double valB = ((Number) rows.get(j + 1)[doubleCol]).doubleValue();

                boolean shouldSwap = ascending ? (valA > valB) : (valA < valB);
                if (shouldSwap) {
                    Object[] temp = rows.get(j);
                    rows.set(j, rows.get(j + 1));
                    rows.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return rows;
    }

    private static long toEpochMillis(Object dateObj) {
        if (dateObj == null) {
            return Long.MAX_VALUE;
        }
        if (dateObj instanceof Timestamp) {
            return ((Timestamp) dateObj).getTime();
        }
        if (dateObj instanceof java.util.Date) {
            return ((java.util.Date) dateObj).getTime();
        }
        if (dateObj instanceof LocalDate) {
            return ((LocalDate) dateObj).toEpochDay() * 86_400_000L;
        }
        try {
            String text = String.valueOf(dateObj).trim();
            if (text.length() >= 10) {
                return LocalDate.parse(text.substring(0, 10)).toEpochDay() * 86_400_000L;
            }
            return Long.MAX_VALUE;
        } catch (Exception e) {
            return Long.MAX_VALUE;
        }
    }

    // =========================================================================
    // 5. BINARY SEARCH — O(log n) Fast ID Lookup on Sorted Rows
    // =========================================================================

    public static Object[] binarySearchById(List<Object[]> rows, int idCol, int targetId) {
        if (rows == null || rows.isEmpty()) {
            return null;
        }

        List<Object[]> sorted = bubbleSortById(new ArrayList<>(rows), idCol, true);
        int low = 0;
        int high = sorted.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midId = ((Number) sorted.get(mid)[idCol]).intValue();

            if (midId == targetId) {
                return sorted.get(mid);
            } else if (midId < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return null;
    }

    // =========================================================================
    // 6. LINEAR SEARCH — O(n) Case-Insensitive Keyword Matching
    // =========================================================================

    public static List<Object[]> linearSearch(List<Object[]> rows, String keyword, int... searchColumns) {
        if (rows == null) {
            return new ArrayList<>();
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(rows);
        }

        String query = keyword.trim().toLowerCase();
        List<Object[]> matches = new ArrayList<>();

        for (Object[] row : rows) {
            for (int col : searchColumns) {
                if (col >= 0 && col < row.length && row[col] != null) {
                    if (String.valueOf(row[col]).toLowerCase().contains(query)) {
                        matches.add(row);
                        break;
                    }
                }
            }
        }

        return matches;
    }

    // =========================================================================
    // 7. HASH MAP INDEXING — O(1) Average Entity Lookup
    // =========================================================================

    public static Map<Integer, CarManager> indexCarsById(List<CarManager> cars) {
        Map<Integer, CarManager> map = new HashMap<>();
        if (cars != null) {
            for (CarManager car : cars) {
                map.put(car.getCarId(), car);
            }
        }
        return map;
    }

    public static Map<Integer, CustomerManager> indexCustomersById(List<CustomerManager> customers) {
        Map<Integer, CustomerManager> map = new HashMap<>();
        if (customers != null) {
            for (CustomerManager customer : customers) {
                map.put(customer.getCustomerId(), customer);
            }
        }
        return map;
    }
}
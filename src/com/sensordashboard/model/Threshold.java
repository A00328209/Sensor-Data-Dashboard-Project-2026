package com.sensordashboard.model;

/*
 * The allowed range for one sensor, e.g. boiler temperature between 60 and 72 °C
 *
 * Either limit can be null, so you can have just a low limit, just a high
 * limit or both. Limits are kept in whatever unit the user typed them in and
 * readings get converted to that unit before they're checked
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class Threshold {

    private final Double low;
    private final Double high;
    private final Unit unit; // unit the user typed the limits in (null means same as the readings)

    public Threshold(Double low, Double high, Unit unit) {
        checkIsRealNumber(low, "Low");
        checkIsRealNumber(high, "High");
        if (low != null && high != null && low > high) {
            throw new IllegalArgumentException("Low limit must be less than the high limit");
        }
        this.low = low;
        this.high = high;
        this.unit = unit;
    }

    // true if the reading is under the low limit or over the high limit
    public boolean isOutside(SensorReading reading) {
        return isBelow(reading) || isAbove(reading);
    }

    public boolean isBelow(SensorReading reading) {
        return low != null && valueInLimitUnit(reading) < low;
    }

    public boolean isAbove(SensorReading reading) {
        return high != null && valueInLimitUnit(reading) > high;
    }

    // low limit in a different unit, for showing on the graph or in the window
    public Double getLow(Unit target) {
        return convert(low, target);
    }

    public Double getHigh(Unit target) {
        return convert(high, target);
    }

    public Double getLow() {
        return low;
    }

    public Double getHigh() {
        return high;
    }

    // Label for the limits, e.g. "°C" or "" if the unit is not known
    public String getUnitLabel() {
        return unit != null ? unit.toString() : "";
    }

    // NaN would never be crossed (comparing with NaN is always false) and Infinity can't be drawn
    private static void checkIsRealNumber(Double limit, String name) {
        if (limit != null && (limit.isNaN() || limit.isInfinite())) {
            throw new IllegalArgumentException(name + " limit must be a real number");
        }
    }

    private double valueInLimitUnit(SensorReading reading) {
        Unit readingUnit = Unit.fromCode(reading.getUnit());
        if (readingUnit == null || unit == null || !readingUnit.compatibleUnits().contains(unit)) {
            return reading.getValue();
        }
        return readingUnit.convert(reading.getValue(), unit);
    }

    private Double convert(Double limit, Unit target) {
        if (limit == null || unit == null || target == null || !unit.compatibleUnits().contains(target)) {
            return limit;
        }
        return unit.convert(limit, target);
    }
}

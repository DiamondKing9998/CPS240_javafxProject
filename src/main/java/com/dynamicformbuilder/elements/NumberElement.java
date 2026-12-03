package com.dynamicformbuilder.elements;

public class NumberElement extends FormElement {

    private final double min;
    private final double max;

    public NumberElement(String id, String label, boolean required, double min, double max) {

        super(id, label, required);
        if (min > max) {

            throw new IllegalArgumentException("min (" + min + ") cannot be greater than max (" + max + ")");

        }

        this.min = min;
        this.max = max;

    }

    public NumberElement(String id, String label, boolean required) {

        this(id, label, required, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);

    }

    public double getMin() { return min; }
    public double getMax() { return max; }

    @Override
    public boolean validate(Object value) {

        if (isEmpty(value)) return super.validate(value);
        double number;
        if (value instanceof Number n) {

            number = n.doubleValue();

        } 
        
        else {

            try {

                number = Double.parseDouble(value.toString().trim());

            } 
            
            catch (NumberFormatException e) {

                return false;

            }

        }

        return !Double.isNaN(number) && number >= min && number <= max;

    }

    @Override
    protected String invalidValueMessage() {

        boolean hasMin = !Double.isInfinite(min);
        boolean hasMax = !Double.isInfinite(max);
        if (hasMin && hasMax) return "Enter a number from " + format(min) + " to " + format(max) + ".";
        if (hasMin) return "Enter a number that is at least " + format(min) + ".";
        if (hasMax) return "Enter a number that is at most " + format(max) + ".";
        return "Enter a valid number.";

    }

    private static String format(double d) {

        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);

    }

}
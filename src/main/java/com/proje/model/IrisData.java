package com.proje.model;

public class IrisData {
    private double[] features;
    private String species;

    public IrisData(double[] features, String species) {
        this.features = features;
        this.species = species;
    }

    public double[] getFeatures() { return features; }
    public String getSpecies() { return species; }
}
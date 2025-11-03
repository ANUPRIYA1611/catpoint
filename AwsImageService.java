package com.udacity.catpoint.imageservice;

public class AwsImageService implements ImageService {
    private final FakeImageService fallback = new FakeImageService();
    @Override public ImageLabel analyze(byte[] image) { return fallback.analyze(image); }
}

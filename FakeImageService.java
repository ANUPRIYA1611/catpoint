package com.udacity.catpoint.imageservice;

public class FakeImageService implements ImageService {
    @Override
    public ImageLabel analyze(byte[] image) {
        if (image == null || image.length == 0) return ImageLabel.NONE;
        return image[0] == 0x7f ? ImageLabel.CAT : ImageLabel.NONE;
    }
}

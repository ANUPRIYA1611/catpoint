package com.udacity.catpoint.imageservice;

public interface ImageService {
    enum ImageLabel { CAT, NONE }
    ImageLabel analyze(byte[] image);
}

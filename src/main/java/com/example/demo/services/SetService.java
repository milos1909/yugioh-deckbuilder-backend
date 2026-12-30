package com.example.demo.services;

import com.example.demo.dto.set.SetDetailsResponse;

public interface SetService {
    SetDetailsResponse findByName(String setName);
}

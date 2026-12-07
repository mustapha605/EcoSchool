package com.awd.schoolclass.client;

import java.util.List;

public record UserResponse(String id, String username, String email, List<String> roles) {
}

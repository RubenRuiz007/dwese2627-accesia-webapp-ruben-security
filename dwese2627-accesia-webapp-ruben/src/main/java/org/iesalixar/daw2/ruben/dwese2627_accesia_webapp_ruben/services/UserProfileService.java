package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;


import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserProfileFormDTO;
import org.springframework.web.multipart.MultipartFile;

public interface UserProfileService {

    UserProfileFormDTO getFormByEmail(String email);

    void updateProfile(String email, UserProfileFormDTO profileDto, MultipartFile profileImageFile);
}

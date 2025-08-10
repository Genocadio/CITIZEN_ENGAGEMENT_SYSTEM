package com.genoyves.ces.dto.request;

    import com.genoyves.ces.enums.AttachmentType;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.NotNull;
    import lombok.Data;

    @Data
    public class AttachmentRequestDto {

        @NotBlank(message = "URL is required")
        private String url;

        @NotNull(message = "Attachment type is required")
        private AttachmentType type;

        private String description;
    }
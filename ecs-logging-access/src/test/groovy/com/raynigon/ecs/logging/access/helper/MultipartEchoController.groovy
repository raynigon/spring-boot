package com.raynigon.ecs.logging.access.helper

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
class MultipartEchoController {

    @PostMapping(path = "multipart", consumes = "multipart/form-data")
    Map<String, Object> uploadMultipart(@RequestPart("file") MultipartFile file, @RequestPart("meta") String meta) {
        return [fileSize: file.size, meta: meta]
    }
}

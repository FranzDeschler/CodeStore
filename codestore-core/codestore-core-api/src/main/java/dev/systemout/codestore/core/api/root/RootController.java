package dev.systemout.codestore.core.api.root;

import dev.systemout.jsonapi.document.JsonApiDocument;
import dev.systemout.jsonapi.document.JsonApiObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/", produces = JsonApiDocument.MEDIA_TYPE)
public class RootController {
    @GetMapping
    public JsonApiDocument getRootResource() {
        return new RootResource()
                .asDocument()
                .setJsonapiObject(new JsonApiObject(new JsonApiMetaInformation()));
    }
}

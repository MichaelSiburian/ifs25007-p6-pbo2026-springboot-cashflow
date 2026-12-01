package org.delcom.ifs25007springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/** Upload satu gambar ke memori (maks 2 MB); isi dibaca saat tombol simpan ditekan. */
final class ImageUpload extends Upload {

    private static final long serialVersionUID = 1L;

    private volatile byte[] data;
    private volatile String fileName;

    ImageUpload(String buttonLabel) {
        setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        setMaxFiles(1);
        setMaxFileSize(2 * 1024 * 1024);
        setUploadButton(new Button(buttonLabel));
        setDropLabel(new Span("atau seret gambar ke sini (PNG, JPG, GIF, WEBP, maks 2 MB)"));
        setUploadHandler(UploadHandler.inMemory((metadata, bytes) -> {
            fileName = metadata.fileName();
            data = bytes;
        }));
        addFileRemovedListener(event -> {
            fileName = null;
            data = null;
        });
    }

    byte[] data() {
        return data;
    }

    String fileName() {
        return fileName;
    }
}

package org.isabel.apis.fiinterface.dto.in;

import java.io.InputStream;

public record File(
        String fileName,
        InputStream contents
) {}

package com.eikb.qap.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Component
public class DocumentParser {
    public String parse(String originalFilename, byte[] bytes) throws IOException {
        String filename = originalFilename == null ? "" : originalFilename.toLowerCase();
        if (filename.endsWith(".pdf")) {
            return parsePdf(bytes);
        }
        if (filename.endsWith(".docx")) {
            return parseDocx(bytes);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF and DOCX files are supported");
    }

    private String parsePdf(byte[] bytes) throws IOException {
        try (org.apache.pdfbox.pdmodel.PDDocument document = Loader.loadPDF(bytes)) {
            return new PDFTextStripper().getText(document);
        }
    }

    private String parseDocx(byte[] bytes) throws IOException {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            StringBuilder builder = new StringBuilder();
            document.getParagraphs().forEach(paragraph -> builder.append(paragraph.getText()).append('\n'));
            return builder.toString();
        }
    }
}

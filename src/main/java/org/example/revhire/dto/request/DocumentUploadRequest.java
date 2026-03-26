package org.example.revhire.dto.request;
import org.example.revhire.enums.DocumentType;
public class DocumentUploadRequest {
    private DocumentType type;
    private String documentUrl;
    public DocumentUploadRequest() {
    }
    public DocumentUploadRequest(DocumentType type, String documentUrl) {
        this.type = type;
        this.documentUrl = documentUrl;
    }
    public DocumentType getType() {
        return type;
    }
    public void setType(DocumentType type) {
        this.type = type;
    }
    public String getDocumentUrl() {
        return documentUrl;
    }
    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }
}

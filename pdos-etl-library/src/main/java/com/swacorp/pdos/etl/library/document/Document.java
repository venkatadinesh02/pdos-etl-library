package com.swacorp.pdos.etl.library.document;

import com.swacorp.pdos.etl.library.exception.DSLTransformException;

public interface Document {

    public <T> T read(String path) throws DSLTransformException;

    public String getDocumentID() ;
}

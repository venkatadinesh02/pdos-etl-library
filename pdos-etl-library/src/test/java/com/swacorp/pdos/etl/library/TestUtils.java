package com.swacorp.pdos.etl.library;

import com.swacorp.pdos.etl.library.document.Document;
import com.swacorp.pdos.etl.library.document.JSONDocument;
import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.Input;
import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.exception.DSLParseException;
import com.swacorp.pdos.etl.library.exception.DSLTransformException;
import com.swacorp.pdos.etl.library.exception.LoadFileTypeException;
import com.swacorp.pdos.etl.library.extract.Extractor;
import com.swacorp.pdos.etl.library.load.Loader;
import com.swacorp.pdos.etl.library.transfom.Transformer;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

public class TestUtils {

    public static String buildStringFromFile(String filePath) throws IOException {
        final ClassLoader classLoader = TestUtils.class.getClassLoader();
        final InputStream stream = classLoader.getResourceAsStream(filePath);
        return IOUtils.toString(stream);
    }

    public static String buildStringFromFile(File file) throws IOException {
        final InputStream stream = new FileInputStream(file);
        return IOUtils.toString(stream);
    }

    public static List<Document> createInputDocuments() throws IOException {
        List<Document> inputDocuments = new ArrayList<>();
        Document employee1 = new JSONDocument(buildStringFromFile("sample-input1.json"));
        Document employee2 = new JSONDocument(buildStringFromFile("sample-input2.json"));
        Document employee3 = new JSONDocument(buildStringFromFile("sample-input-document3.json"));
        Document employee4 = new JSONDocument(buildStringFromFile("sample-input-document4.json"));

        inputDocuments.add(employee1);
        inputDocuments.add(employee2);
        inputDocuments.add(employee3);
        inputDocuments.add(employee4);

        return inputDocuments;
    }

    public static List<List<String>> getColumnsFromRows(List<String[]> rows, boolean excludeHeaderRow) {
        final List<List<String>> columns = new ArrayList<>();
        int columnIndex = 0;
        for (int i = 0; i < rows.get(0).length; i++) {
            final List<String> newColumn = new ArrayList<>();
            for (final String[] row : rows) {
                newColumn.add(row[columnIndex]); //NOPMD
            }
            columns.add(newColumn);
            columnIndex++;
        }

        if (excludeHeaderRow) {
            columns.forEach(n -> n.remove(0));
        }

        return columns;
    }

    public static OutputResponse extractTransformLoad(Input input) throws DSLParseException, DSLTransformException, FileNotFoundException, UnsupportedEncodingException, LoadFileTypeException {

        //Extract
        final Extractor extractor = new Extractor();
        final ExtractToTransformDto extractorResponse = extractor.extract(input);

        //Transform
        final Transformer transformer = new Transformer();
        final TransformToLoadDto transformToLoadDto = transformer.transform(extractorResponse);

        //Load
        final Loader loader = new Loader();
        return loader.load(transformToLoadDto);

    }
}

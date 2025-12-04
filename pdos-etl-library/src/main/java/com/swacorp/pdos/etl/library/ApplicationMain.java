package com.swacorp.pdos.etl.library;

import com.swacorp.pdos.etl.library.dto.ExtractToTransformDto;
import com.swacorp.pdos.etl.library.dto.Input;
import com.swacorp.pdos.etl.library.dto.OutputResponse;
import com.swacorp.pdos.etl.library.dto.TransformToLoadDto;
import com.swacorp.pdos.etl.library.enumerable.EncryptionType;
import com.swacorp.pdos.etl.library.enumerable.FileDelimiter;
import com.swacorp.pdos.etl.library.enumerable.FileType;
import com.swacorp.pdos.etl.library.enumerable.NullFormat;
import com.swacorp.pdos.etl.library.enumerable.SortingDirection;
import com.swacorp.pdos.etl.library.extract.Extractor;
import com.swacorp.pdos.etl.library.load.Load;
import com.swacorp.pdos.etl.library.load.Loader;
import com.swacorp.pdos.etl.library.model.EncryptionAttributes;
import com.swacorp.pdos.etl.library.model.FieldTransform;
import com.swacorp.pdos.etl.library.model.TransformMetadata;
import com.swacorp.pdos.etl.library.transfom.Transformer;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.io.IOUtils;
import org.springframework.context.annotation.ComponentScan;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

@ComponentScan("com.swacorp.pdos.orchestration")
@Log4j2
public class ApplicationMain {

    private static TransformMetadata transformMetadata = new TransformMetadata(
            "`testFile`",
            FileType.CSV,
            FileDelimiter.COMMA,
            "YYYY/MM/dd hh:mm:ss",
            "America/Chicago",
            "0000/00/00",
            NullFormat.NULL,
            SortingDirection.ASCENDING,
            "",
            "",
            new ArrayList<>(),
            Charset.defaultCharset(),
            "JoinWithDelimiter(`,`,`employeeId`,`name`,`date`)",
            "",
            new EncryptionAttributes(EncryptionType.PGP,""),
            false,
            new ArrayList<>());

    private static List<FieldTransform> fieldTransforms = new ArrayList<>();

    private static String exampleEmployee1 = "sample-input2.json";

    /**
     * Temporary main for starting a camel pipeline
     * @param args
     *
     * @throws Exception
     */
    public static void main(String... args) throws Exception {
        //setup
        List<String> employees = new ArrayList<>();
        employees.add(buildStringFromFile(exampleEmployee1));

        fieldTransforms.add(new FieldTransform("fields[0].employeeId","Join(`e`,#id)"));
        fieldTransforms.add(new FieldTransform("fields[1].name","JoinWithDelimiter(` `,$PPI.first,$PPI.last)"));
        fieldTransforms.add(new FieldTransform("fields[2].date","`^2020-11-04T12:00:00Z`"));
        fieldTransforms.add(new FieldTransform("fields[3].firstCharacters","GetFirstCharacters(`#2`, `hello`)"));
        fieldTransforms.add(new FieldTransform("fields[4].lastCharacters","GetLastCharacters(`#2`, `hello`)"));
        fieldTransforms.add(new FieldTransform("fields[5].leadingZeros","LeadingZeros(`#2`, `hello`)"));
        fieldTransforms.add(new FieldTransform("fields[6].formatAsSSN","FormatAsSSN(`#123456789`)"));
        fieldTransforms.add(new FieldTransform("fields[7].formatAsDashPhoneNumber","FormatAsDashPhoneNumber(`#1234567890`)"));
        fieldTransforms.add(new FieldTransform("fields[8].removeNonDigitCharacters","RemoveNonDigitCharacters(`skjdf3224lkjsd89`)"));
        fieldTransforms.add(new FieldTransform("fields[9].removeLeadingWhiteSpace","RemoveLeadingWhiteSpace(`     hello`)"));
        fieldTransforms.add(new FieldTransform("fields[10].fixedWidth","FixedWidth(`#3`, `RobertXu`)"));
        fieldTransforms.add(new FieldTransform("fields[11].regexString","RegexString(`307.*`, `8853078949`)"));
        fieldTransforms.add(new FieldTransform("fields[12].convertRegionName","ConvertRegionName(`Texas`)"));
        fieldTransforms.add(new FieldTransform("fields[13].currentPassportId","INT5143_OQS_GetLatestPassportField(|identificationData[?(@.identification == 'Passport')], `id`)"));
        fieldTransforms.add(new FieldTransform("fields[14].convertISO2CountryCodeToISO3","ConvertISO2CountryCodeToISO3(`CY`)"));
        fieldTransforms.add(new FieldTransform("fields[15].ReplaceRegex","ReplaceRegex(`Mc*Donald`, `[^a-zA-Z]`, ` `)"));



        Input input = new Input(employees, fieldTransforms, transformMetadata);

        //extract
        Extractor extractor = new Extractor();
        ExtractToTransformDto extractToTransformDto = extractor.extract(input);

        //transform
        Transformer transformer = new Transformer();
        TransformToLoadDto transformToLoadDto = transformer.transform(extractToTransformDto);

        //load
        Load loader = new Loader();
        OutputResponse output = loader.load(transformToLoadDto);

        //Write to file
        try (FileOutputStream stream = new FileOutputStream(output.getFileName())) {
            stream.write(output.getFile());
        }

    }

    public static String buildStringFromFile(String filePath) throws IOException {
        final ClassLoader classLoader = ApplicationMain.class.getClassLoader();
        final InputStream stream = classLoader.getResourceAsStream(filePath);
        return IOUtils.toString(stream);
    }
}


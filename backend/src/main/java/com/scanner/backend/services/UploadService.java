package com.scanner.backend.services;

import com.scanner.backend.dtos.CinData;
import com.scanner.backend.entities.Card;
import com.scanner.backend.repositories.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class UploadService {
    @Autowired
    CardRepository cardRepository;

    public String cleanText(String text) {
        return text
                .replace("\\r", "\n")
                .replace("\\n", "\n")
                .replaceAll("[^a-zA-Z0-9À-ÿ\\n. ]", " ")
                .replaceAll(" +", " ")
                .trim();
    }


    public CinData parseCne(String text) {

        CinData data = new CinData();

        String[] lines = text.split("\n");

        List<String> validLines = new ArrayList<>();

        for (String line : lines) {

            String clean = line.trim();

            // Skip useless OCR lines
            if (
                    clean.isEmpty() ||
                            clean.toLowerCase().contains("royaume") ||
                            clean.toLowerCase().contains("maroc") ||
                            clean.toLowerCase().contains("carte") ||
                            clean.toLowerCase().contains("identite") ||
                            clean.length() < 3
            ) {
                continue;
            }

            validLines.add(clean);

            // CIN detection
            if (clean.matches(".*[A-Z]{1,2}\\d{6}.*")) {

                String cin =
                        clean.replaceAll("[^A-Z0-9]", "");

                // OCR corrections
                cin = cin
                        .replace("O", "0")
                        .replace("I", "1")
                        .replace("S", "9");

                data.cin = cin;
            }

            // Date detection
            if (clean.matches(".*\\d{2}[./-]?\\d{2}[./-]?\\d{4}.*")) {

                String extracted =
                        clean.replaceAll("[^0-9]", "");

                if (extracted.length() >= 8) {

                    extracted = extracted.substring(0, 8);

                    String day =
                            extracted.substring(0,2);

                    String month =
                            extracted.substring(2,4);

                    String year =
                            extracted.substring(4);

                    int monthInt =
                            Integer.parseInt(month);

                    // Validate month
                    if (monthInt >= 1 && monthInt <= 12) {

                        data.expiryDate =
                                day + "." +
                                        month + "." +
                                        year;
                    }
                }
            }

            // for adresse
            if (

                    clean.toLowerCase().contains("adresse") ||
                            clean.toLowerCase().contains("address") ||
                            clean.toLowerCase().contains("domicile") ||

                            clean.contains("العنوان") ||
                            clean.contains("شارع") ||
                            clean.contains("زنقة") ||
                            clean.contains("حي") ||

                            clean.toLowerCase().matches(
                                    ".*(rue|bd|boulevard|avenue|av|imm|immeuble|residence|lot|quartier|hay).*"
                            )
            ) {

                if (
                        data.address == null ||
                                clean.length() > data.address.length()
                ) {

                    data.address = clean;
                }
            }

            // sex

            if (

                    clean.toLowerCase().matches(".*\\b(m|f)\\b.*") ||

                            clean.toLowerCase().contains("sexe") ||
                            clean.toLowerCase().contains("sex") ||

                            clean.toLowerCase().contains("masculin") ||
                            clean.toLowerCase().contains("feminin") ||

                            clean.contains("ذكر") ||
                            clean.contains("أنثى")
            ) {

                if (clean.toLowerCase().contains("f")
                        || clean.toLowerCase().contains("feminin")
                        || clean.contains("أنثى")) {

                    data.sex = "F";

                } else {

                    data.sex = "M";
                }
            }


            // etat civil
            Matcher m2 = Pattern.compile("\\b\\d{4}[ /-]?\\d{1,6}\\b")
                    .matcher(text);

            if (m2.find()) {

                String value = m2.group().replaceAll("\\s+", "");

                value = value.replace(" ", "/")
                        .replace("-", "/");

                if (value.contains("/")) {
                    data.etatCivilNumber = value;
                } else if (value.length() > 4) {
                    data.etatCivilNumber =
                            value.substring(0,4) + "/" + value.substring(4);
                }
            }
        }




        // Extract probable name
        if (validLines.size() > 0) {
            data.name = validLines.get(0);
        }

        if (validLines.size() > 1) {
            data.lastName = validLines.get(1)
                    .replaceAll("^[^A-Z]+", "")
                    .trim();
        }

        return data;
    }


    public String ocr_image(MultipartFile file) throws Exception {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("apikey", "K85030920588957");
        body.add("language", "eng");
        body.add("OCREngine", "2");
        body.add("scale", "true");
        body.add("detectOrientation", "true");
        body.add("isOverlayRequired", "false");

        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };

        body.add("file", resource);

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "https://api.ocr.space/parse/image",
                request,
                String.class
        );

        // Parse JSON response
        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(response.getBody());

        // Extract ONLY ParsedText
        return root
                .path("ParsedResults")
                .get(0)
                .path("ParsedText")
                .asText();
    }



    public void saveData(CinData cinData){
        Card card = new Card();

        card.setName(cinData.getName());
        card.setLastName(cinData.getLastName());
        card.setAddress(cinData.getAddress());
        card.setSex(cinData.getSex());
        card.setEtatCivilNumber(cinData.getEtatCivilNumber());
        card.setCode(cinData.getCin());
        card.setExpiryDate(cinData.getExpiryDate());

        cardRepository.save(card);
    }
}

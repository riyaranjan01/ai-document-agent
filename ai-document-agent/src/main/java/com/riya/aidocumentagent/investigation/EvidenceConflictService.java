package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EvidenceConflictService {

    private static final Pattern CANCELLATION_HOURS =
            Pattern.compile("(\\d+)\\s*hours?", Pattern.CASE_INSENSITIVE);

    public boolean hasConflict(List<Document> evidence) {

        if (evidence == null || evidence.size() < 2) {
            return false;
        }

        Integer cancellationHours = null;

        for (Document document : evidence) {

            String text = document.getText();

            if (text == null) {
                continue;
            }

            Matcher matcher =
                    CANCELLATION_HOURS.matcher(text);

            while (matcher.find()) {

                int hours =
                        Integer.parseInt(matcher.group(1));

                if (cancellationHours == null) {
                    cancellationHours = hours;
                } else if (cancellationHours != hours) {
                    return true;
                }
            }
        }

        return false;
    }
}
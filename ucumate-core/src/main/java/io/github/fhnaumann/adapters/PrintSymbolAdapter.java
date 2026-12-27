package io.github.fhnaumann.adapters;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * Print symbols can contain markup. Only the text is kept, i.e. <code>a&lt;sub&gt;j&lt;/sub&gt;</code> is read as <code>aj</code>.
 */
public class PrintSymbolAdapter extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser parser, DeserializationContext ctx) throws IOException {
        if(!parser.hasToken(JsonToken.START_OBJECT)) {
            return parser.getText();
        }
        // Each text and each nested element is a field, in the same order as in the file. Line breaks and indentation
        // between the elements are already skipped by the parser.
        StringBuilder text = new StringBuilder();
        while(parser.nextToken() != JsonToken.END_OBJECT) {
            parser.nextToken();
            text.append(deserialize(parser, ctx));
        }
        return text.toString();
    }
}

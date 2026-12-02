package github.io.vv1sion.exCombat.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

class TextParserTest {

    @Test
    void normalizeConvertsLegacyColorCodes() {
        assertEquals("<red>Hi<bold>!", TextParser.normalize("&cHi&l!"));
    }

    @Test
    void normalizeAcceptsSectionSignAndUppercase() {
        assertEquals("<green>x<gold>", TextParser.normalize("§ax&6"));
        assertEquals("<red>x", TextParser.normalize("&Cx"));
    }

    @Test
    void normalizeLeavesUnknownCodesAndPlainTextUntouched() {
        assertEquals("a &z b", TextParser.normalize("a &z b"));
        assertEquals("plain", TextParser.normalize("plain"));
    }

    @Test
    void parseDisablesItalicByDefault() {
        Component component = TextParser.parse("text");

        assertEquals(TextDecoration.State.FALSE, component.decoration(TextDecoration.ITALIC));
    }

    @Test
    void parseResolvesPlaceholdersAndColors() {
        Component component = TextParser.parse(TextParser.normalize("&cLeft: <seconds>s"), Placeholder.unparsed("seconds", "7"));

        assertEquals("Left: 7s", PlainTextComponentSerializer.plainText().serialize(component));
        assertEquals(NamedTextColor.RED, component.color());
    }

    @Test
    void parseKeepsUnparsedPlaceholderInert() {
        Component component = TextParser.parse("<seconds>", Placeholder.unparsed("seconds", "<red>boom"));

        assertEquals("<red>boom", PlainTextComponentSerializer.plainText().serialize(component));
    }
}

package fr.mazure.homepagemanager.data.linkchecker.insidejavanewscast.test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import fr.mazure.homepagemanager.data.linkchecker.insidejavanewscast.InsideJavaNewscastLinkContentParser;
import fr.mazure.homepagemanager.data.linkchecker.test.LinkDataExtractorTestBase;

/**
 * Tests of InsideJavaNewscastLinkContentParser
 */
class InsideJavaNewscastLinkContentParserTest extends LinkDataExtractorTestBase {

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/|Everything Great in JDK 28 - Inside Java Newscast #118",
        "https://inside.java/newscast/100/|Try the New Valhalla EA Build - Inside Java Newscast #100",
        }, delimiter = '|')
    void testTitle(final String url,
                   final String expectedTitle) {
        checkTitle(InsideJavaNewscastLinkContentParser.class, url, expectedTitle);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/",
        "https://inside.java/newscast/100/",
        }, delimiter = '|')
    void testNoSubtitle(final String url) {
        checkNoSubtitle(InsideJavaNewscastLinkContentParser.class, url);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/|HTML",
        "https://inside.java/newscast/100/|HTML",
        }, delimiter = '|')
    void testFormat(final String url,
                    final String expectedFormat) {
        checkFormat(InsideJavaNewscastLinkContentParser.class, url, expectedFormat);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/|en",
        "https://inside.java/newscast/100/|en",
        }, delimiter = '|')
    void testLanguage(final String url,
                      final String expectedLanguage) {
        checkLanguage(InsideJavaNewscastLinkContentParser.class, url, expectedLanguage);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/|2026-12-05",
        "https://inside.java/newscast/100/|2025-11-06",
        }, delimiter = '|')
    void testPublicationDate(final String url,
                             final String expectedPublicationDate) {
        checkPublicationDate(InsideJavaNewscastLinkContentParser.class, url, expectedPublicationDate);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/|Nicolai||Parlog",
        "https://inside.java/newscast/100/|Nicolai||Parlog",
        }, delimiter = '|')
    void test1Author(final String url,
                     final String expectedFirstName,
                     final String expectedMiddleName,
                     final String expectedLastName) {
        check1Author(InsideJavaNewscastLinkContentParser.class,
                     url,
                     null,
                     expectedFirstName,
                     expectedMiddleName,
                     expectedLastName,
                     null,
                     null);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/newscast/118/|https://www.youtube.com/watch?v=hrvxsCMveNM",
        "https://inside.java/newscast/100/|https://www.youtube.com/watch?v=Eua3nTkye2Y",
        }, delimiter = '|')
    void testOtherLink(final String url,
                       final String expectedOtherLink) {
        checkOtherLink(InsideJavaNewscastLinkContentParser.class, url, expectedOtherLink);
    }
}

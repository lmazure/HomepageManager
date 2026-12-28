package fr.mazure.homepagemanager.data.linkchecker.insidejavapodcast.test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import fr.mazure.homepagemanager.data.linkchecker.insidejavapodcast.InsideJavaPodcastLinkContentParser;
import fr.mazure.homepagemanager.data.linkchecker.test.LinkDataExtractorTestBase;

/**
 * Tests of InsideJavaPodcastLinkContentParser
 */
class InsideJavaPodcastLinkContentParserTest extends LinkDataExtractorTestBase {

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|Episode 78 “AI Transformation Strategies” [I/O]",
        "https://inside.java/podcast/71/|Episode 71 “Security in Java” [AtA]",
        "https://inside.java/podcast/1/|Episode 1 “Welcome to Inside Java!”",
        "https://inside.java/2026/08/20/podcast-067/|Episode 67 “Keeping Up With the Java Release Train” [I/O]",
        }, delimiter = '|')
    void testTitle(final String url,
                   final String expectedTitle) {
        checkTitle(InsideJavaPodcastLinkContentParser.class, url, expectedTitle);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/",
        "https://inside.java/podcast/71/",
        }, delimiter = '|')
    void testNoSubtitle(final String url) {
        checkNoSubtitle(InsideJavaPodcastLinkContentParser.class, url);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|MP3",
        "https://inside.java/podcast/71/|MP3",
        }, delimiter = '|')
    void testFormat(final String url,
                    final String expectedFormat) {
        checkFormat(InsideJavaPodcastLinkContentParser.class, url, expectedFormat);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|en",
        "https://inside.java/podcast/71/|en",
        }, delimiter = '|')
    void testLanguage(final String url,
                      final String expectedLanguage) {
        checkLanguage(InsideJavaPodcastLinkContentParser.class, url, expectedLanguage);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|2026-12-17",
        "https://inside.java/podcast/71/|2026-09-24",
        "https://inside.java/podcast/1/|2020-09-02",
        "https://inside.java/2026/08/20/podcast-067/|2026-08-20",
        "https://inside.java/podcast/45/|2026-02-13",
        }, delimiter = '|')
    void testPublicationDate(final String url,
                             final String expectedPublicationDate) {
        checkPublicationDate(InsideJavaPodcastLinkContentParser.class, url, expectedPublicationDate);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|2026-12-17",
        "https://inside.java/podcast/71/|2026-09-24",
        }, delimiter = '|')
    void testCreationDate(final String url,
                          final String expectedCreationDate) {
        checkCreationDate(InsideJavaPodcastLinkContentParser.class, url, expectedCreationDate);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|PT18M32S",
        "https://inside.java/podcast/71/|PT33M17S",
        "https://inside.java/podcast/1/|PT17M58S",
        "https://inside.java/2026/08/20/podcast-067/|PT34M26S",
        "https://inside.java/podcast/45/|PT4M46S",
        }, delimiter = '|')
    void testDuration(final String url,
                      final String expectedDuration) {
        checkDuration(InsideJavaPodcastLinkContentParser.class, url, expectedDuration);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/78/|Albert||Attard|Lize||Raes",
        "https://inside.java/podcast/71/|Sean||Mullan|Nicolai||Parlog",
        "https://inside.java/2026/08/20/podcast-067/|Danish||Nawab|Billy||Korando",
        }, delimiter = '|')
    void test2Authors(final String url,
                      final String expectedFirstName1,
                      final String expectedMiddleName1,
                      final String expectedLastName1,
                      final String expectedFirstName2,
                      final String expectedMiddleName2,
                      final String expectedLastName2) {
        check2Authors(InsideJavaPodcastLinkContentParser.class,
                      url,
                      // author 1
                      null,
                      expectedFirstName1,
                      expectedMiddleName1,
                      expectedLastName1,
                      null,
                      null,
                      // author 2
                      null,
                      expectedFirstName2,
                      expectedMiddleName2,
                      expectedLastName2,
                      null,
                      null);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/1/|Chad||Arimura|David||Delabassee",
        }, delimiter = '|')
    void test2AuthorsWithAlumSuffix(final String url,
                                    final String expectedFirstName1,
                                    final String expectedMiddleName1,
                                    final String expectedLastName1,
                                    final String expectedFirstName2,
                                    final String expectedMiddleName2,
                                    final String expectedLastName2) {
        check2Authors(InsideJavaPodcastLinkContentParser.class,
                      url,
                      // author 1
                      null,
                      expectedFirstName1,
                      expectedMiddleName1,
                      expectedLastName1,
                      null,
                      null,
                      // author 2
                      null,
                      expectedFirstName2,
                      expectedMiddleName2,
                      expectedLastName2,
                      null,
                      null);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/45/|Nicolai||Parlog",
        }, delimiter = '|')
    void test1Author(final String url,
                     final String expectedFirstName,
                     final String expectedMiddleName,
                     final String expectedLastName) {
        check1Author(InsideJavaPodcastLinkContentParser.class,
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
        "https://inside.java/podcast/78/|https://www.youtube.com/watch?v=RjRzUpIcpAc",
        "https://inside.java/podcast/71/|https://www.youtube.com/watch?v=Hlth1BHTpLw",
        "https://inside.java/podcast/1/|https://www.youtube.com/watch?v=NmetaEV0rMo",
        "https://inside.java/2026/08/20/podcast-067/|https://www.youtube.com/watch?v=_49LxL6QqlI",
        }, delimiter = '|')
    void testOtherLink(final String url,
                       final String expectedOtherLink) {
        checkOtherLink(InsideJavaPodcastLinkContentParser.class, url, expectedOtherLink);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://inside.java/podcast/45/",
        }, delimiter = '|')
    void testNoOtherLink(final String url) {
        checkNoOtherLink(InsideJavaPodcastLinkContentParser.class, url);
    }
}

package fr.mazure.homepagemanager.data.linkchecker.signalsandthreads.test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import fr.mazure.homepagemanager.data.linkchecker.signalsandthreads.SignalsAndThreadsLinkContentParser;
import fr.mazure.homepagemanager.data.linkchecker.test.LinkDataExtractorTestBase;

/**
 * Tests of SignalsAndThreadsLinkContentParser
 */
class SignalsAndThreadsLinkContentParserTest extends LinkDataExtractorTestBase {

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|Learning Goals and the Goals of Learning: Teaching in the Age of AI",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|Finding Signal in the Noise: Machine Learning and the Markets",
        "https://signalsandthreads.com/an-inside-look-at-jane-streets-tech-internship/|An inside look at Jane Street's tech internship",
        "https://signalsandthreads.com/introducing-signals-&-threads/|Introducing Signals and Threads",
        }, delimiter = '|')
    void testTitle(final String url,
                   final String expectedTitle) {
        checkTitle(SignalsAndThreadsLinkContentParser.class, url, expectedTitle);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/",
        "https://signalsandthreads.com/finding-signal-in-the-noise/",
        }, delimiter = '|')
    void testNoSubtitle(final String url) {
        checkNoSubtitle(SignalsAndThreadsLinkContentParser.class, url);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|MP3",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|MP3",
        }, delimiter = '|')
    void testFormat(final String url,
                    final String expectedFormat) {
        checkFormat(SignalsAndThreadsLinkContentParser.class, url, expectedFormat);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|en",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|en",
        }, delimiter = '|')
    void testLanguage(final String url,
                      final String expectedLanguage) {
        checkLanguage(SignalsAndThreadsLinkContentParser.class, url, expectedLanguage);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|2026-09-23",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|2025-03-10",
        "https://signalsandthreads.com/an-inside-look-at-jane-streets-tech-internship/|2020-11-04",
        "https://signalsandthreads.com/introducing-signals-&-threads/|2020-09-02",
        }, delimiter = '|')
    void testPublicationDate(final String url,
                             final String expectedPublicationDate) {
        checkPublicationDate(SignalsAndThreadsLinkContentParser.class, url, expectedPublicationDate);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|2026-09-23",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|2025-03-10",
        }, delimiter = '|')
    void testCreationDate(final String url,
                          final String expectedCreationDate) {
        checkCreationDate(SignalsAndThreadsLinkContentParser.class, url, expectedCreationDate);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|PT1H36M37S",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|PT59M45S",
        "https://signalsandthreads.com/an-inside-look-at-jane-streets-tech-internship/|PT1H2M52S",
        "https://signalsandthreads.com/introducing-signals-&-threads/|PT45S",
        }, delimiter = '|')
    void testDuration(final String url,
                      final String expectedDuration) {
        checkDuration(SignalsAndThreadsLinkContentParser.class, url, expectedDuration);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|Aaron||Bauer|Yaron||Minsky",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|In|Young|Cho|Yaron||Minsky",
        }, delimiter = '|')
    void test2Authors(final String url,
                      final String expectedFirstName1,
                      final String expectedMiddleName1,
                      final String expectedLastName1,
                      final String expectedFirstName2,
                      final String expectedMiddleName2,
                      final String expectedLastName2) {
        check2Authors(SignalsAndThreadsLinkContentParser.class,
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
        "https://signalsandthreads.com/an-inside-look-at-jane-streets-tech-internship/|Jeanne||van Briesen|Matt||Else|Grace||Zhang|Yaron||Minsky",
        }, delimiter = '|')
    void test4Authors(final String url,
                      final String expectedFirstName1,
                      final String expectedMiddleName1,
                      final String expectedLastName1,
                      final String expectedFirstName2,
                      final String expectedMiddleName2,
                      final String expectedLastName2,
                      final String expectedFirstName3,
                      final String expectedMiddleName3,
                      final String expectedLastName3,
                      final String expectedFirstName4,
                      final String expectedMiddleName4,
                      final String expectedLastName4) {
        check4Authors(SignalsAndThreadsLinkContentParser.class,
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
                      null,
                      // author 3
                      null,
                      expectedFirstName3,
                      expectedMiddleName3,
                      expectedLastName3,
                      null,
                      null,
                      // author 4
                      null,
                      expectedFirstName4,
                      expectedMiddleName4,
                      expectedLastName4,
                      null,
                      null);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/introducing-signals-&-threads/|Yaron||Minsky",
        }, delimiter = '|')
    void test1Author(final String url,
                     final String expectedFirstName,
                     final String expectedMiddleName,
                     final String expectedLastName) {
        check1Author(SignalsAndThreadsLinkContentParser.class,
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
        "https://signalsandthreads.com/learning-goals-and-the-goals-of-learning-teaching-in-the-age-of-ai/|https://www.youtube.com/watch?v=qN6OM1IzjIE",
        "https://signalsandthreads.com/language-design/|https://www.youtube.com/watch?v=t7eNBh-zrOQ",
        "https://signalsandthreads.com/what-is-an-operating-system/|https://www.youtube.com/watch?v=QQKD3ul0R0U",
        "https://signalsandthreads.com/an-inside-look-at-jane-streets-tech-internship/|https://www.youtube.com/watch?v=V06-rpAllKg",
        "https://signalsandthreads.com/finding-signal-in-the-noise/|https://www.youtube.com/watch?v=g7dUgMneyEI",
        }, delimiter = '|')
    void testOtherLink(final String url,
                       final String expectedOtherLink) {
        checkOtherLink(SignalsAndThreadsLinkContentParser.class, url, expectedOtherLink);
    }

    @SuppressWarnings("static-method")
    @ParameterizedTest
    @CsvSource(value = {
        "https://signalsandthreads.com/introducing-signals-&-threads/",
        }, delimiter = '|')
    void testNoOtherLink(final String url) {
        checkNoOtherLink(SignalsAndThreadsLinkContentParser.class, url);
    }
}

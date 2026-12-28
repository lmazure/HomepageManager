package fr.mazure.homepagemanager.data.linkchecker.insidejavanewscast;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.mazure.homepagemanager.data.dataretriever.CachedSiteDataRetriever;
import fr.mazure.homepagemanager.data.dataretriever.SiteSlurper;
import fr.mazure.homepagemanager.data.linkchecker.ContentParserException;
import fr.mazure.homepagemanager.data.linkchecker.ExtractedLinkData;
import fr.mazure.homepagemanager.data.linkchecker.LinkContentParserUtils;
import fr.mazure.homepagemanager.data.linkchecker.LinkDataExtractor;
import fr.mazure.homepagemanager.data.linkchecker.TextParser;
import fr.mazure.homepagemanager.utils.DateTimeHelper;
import fr.mazure.homepagemanager.utils.internet.HtmlHelper;
import fr.mazure.homepagemanager.utils.internet.YouTubeHelper;
import fr.mazure.homepagemanager.utils.xmlparsing.AuthorData;
import fr.mazure.homepagemanager.utils.xmlparsing.LinkFormat;

/**
 * Data extractor for Inside Java Newscast
 */
public class InsideJavaNewscastLinkContentParser extends LinkDataExtractor {

    private static final String s_sourceName = "Inside Java Newscast";

    private final String _title;
    private final Optional<TemporalAccessor> _creationDate;
    private final Optional<TemporalAccessor> _publicationDate;
    private final List<AuthorData> _authors;
    private final Optional<ExtractedLinkData> _otherLink;
    private final List<ExtractedLinkData> _links;
    private final Locale _language;

    private static final TextParser s_titleParser
        = new TextParser("<h1>",
                         "</h1>",
                         s_sourceName,
                         "title");
    private static final TextParser s_youtubeLinkParser
        = new TextParser("<iframe[^>]+src=\"https://www\\.youtube(?:-nocookie)?\\.com/embed/",
                         "[A-Za-z0-9_-]+",
                         "[?\"]",
                         s_sourceName,
                         "YouTube link");
    private static final Pattern s_bylinePattern
        = Pattern.compile("<span class=\"Byline-[^\"]*-byline\">\\s*by\\s+(.*?)\\s+on\\s+([A-Z][a-z]+ \\d+, \\d{4})\\s*</span>",
                          Pattern.DOTALL);
    private static final DateTimeFormatter s_dateFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);

    /**
     * Constructor
     *
     * @param url URL of the link
     * @param retriever cache data retriever
     * @throws ContentParserException Failure to extract the information
     */
    public InsideJavaNewscastLinkContentParser(final String url,
                                               final CachedSiteDataRetriever retriever) throws ContentParserException {
        super(url, retriever);

        final SiteSlurper slurper = new SiteSlurper(getRetriever(), url);
        final String data = slurper.getContent();

        _title = HtmlHelper.cleanContent(s_titleParser.extract(data));

        final Matcher bylineMatcher = s_bylinePattern.matcher(data);
        if (!bylineMatcher.find()) {
            throw new ContentParserException("Failed to find byline in " + s_sourceName);
        }
        _authors = new ArrayList<>(LinkContentParserUtils.getAuthors(HtmlHelper.cleanContent(bylineMatcher.group(1))));
        _publicationDate = Optional.of(LocalDate.parse(bylineMatcher.group(2), s_dateFormatter));

        final Optional<String> embeddedVideoId = s_youtubeLinkParser.extractOptional(data);
        Optional<String> youtubeLink = embeddedVideoId.map(s -> "https://www.youtube.com/watch?v=" + s);
        if (youtubeLink.isEmpty()) {
            // the video is not embedded in some pages, search for it on YouTube
            youtubeLink = YouTubeHelper.getVideoURL("Java", _title, getRetriever());
        }
        Optional<ExtractedLinkData> otherLink = getOtherLinkFromYouTube(youtubeLink);
        if (embeddedVideoId.isEmpty() &&
            otherLink.isPresent() &&
            !titleMatches(otherLink.get().title(), _title)) {
            // the search returned an unrelated video
            otherLink = Optional.empty();
        }
        _otherLink = otherLink;

        _creationDate = DateTimeHelper.getMinTemporalAccessor(_publicationDate, _otherLink.map(link -> link.publicationDate().get()));

        _language = Locale.ENGLISH;
        _links = initializeLinks();
    }

    /**
     * Determine if the link is managed
     *
     * @param url link
     * @return true if the link is managed
     */
    public static boolean isUrlManaged(final String url) {
        return url.matches("https://inside\\.java/newscast/\\d+/?");
    }

    @Override
    public String getTitle() {
        return _title;
    }

    @Override
    public Optional<String> getSubtitle() {
        return Optional.empty();
    }

    @Override
    public LinkFormat[] getFormats() {
        return new LinkFormat[] { LinkFormat.HTML };
    }

    @Override
    public Optional<TemporalAccessor> getCreationDate() {
        return _creationDate;
    }

    @Override
    public Optional<TemporalAccessor> getPublicationDate() {
        return _publicationDate;
    }

    @Override
    public List<AuthorData> getSureAuthors() {
        return _authors;
    }

    @Override
    public List<AuthorData> getProbableAuthors() {
        return Collections.emptyList();
    }

    @Override
    public List<AuthorData> getPossibleAuthors() {
        return Collections.emptyList();
    }

    private List<ExtractedLinkData> initializeLinks() {
        final ExtractedLinkData linkData = new ExtractedLinkData(_title,
                                                                 new String[]{},
                                                                 getUrl(),
                                                                 Optional.empty(),
                                                                 Optional.empty(),
                                                                 getFormats(),
                                                                 new Locale[] { _language },
                                                                 Optional.empty(),
                                                                 _publicationDate);
        final List<ExtractedLinkData> list = new ArrayList<>(2);
        list.add(linkData);
        if (_otherLink.isPresent()) {
            list.add(_otherLink.get());
        }
        return list;
    }

    @Override
    public List<ExtractedLinkData> getLinks() {
        return _links;
    }

    @Override
    public Locale getLanguage() {
        return _language;
    }

    private static boolean titleMatches(final String firstTitle,
                                        final String secondTitle) {
        final String t1 = normalizeTitle(firstTitle);
        final String t2 = normalizeTitle(secondTitle);
        return t1.contains(t2) || t2.contains(t1);
    }

    private static String normalizeTitle(final String title) {
        return title.replace('’', '\'')
                    .replaceAll("\\s+", " ")
                    .trim()
                    .toLowerCase(Locale.ENGLISH);
    }
}

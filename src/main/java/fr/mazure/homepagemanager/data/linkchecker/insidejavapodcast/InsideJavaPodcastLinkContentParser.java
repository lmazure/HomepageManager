package fr.mazure.homepagemanager.data.linkchecker.insidejavapodcast;

import java.io.IOException;
import java.io.StringReader;
import java.time.Duration;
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

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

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
 * Data extractor for Inside Java Podcast
 */
public class InsideJavaPodcastLinkContentParser extends LinkDataExtractor {

    private static final String s_sourceName = "Inside Java Podcast";
    private static final String s_rssFeedUrl = "https://insidejava.libsyn.com/rss";

    private final String _title;
    private final String _linkUrl;
    private final Optional<TemporalAccessor> _creationDate;
    private final Optional<TemporalAccessor> _publicationDate;
    private final Optional<Duration> _duration;
    private final List<AuthorData> _authors;
    private final Optional<ExtractedLinkData> _otherLink;
    private final List<ExtractedLinkData> _links;
    private final Locale _language;

    private static final TextParser s_titleParser
        = new TextParser("<h1>",
                         "</h1>",
                         s_sourceName,
                         "title");
    private static final TextParser s_redirectParser
        = new TextParser("<meta http-equiv=\"refresh\" content=\"0; url='",
                         "'",
                         s_sourceName,
                         "redirection URL");
    private static final TextParser s_libsynIdParser
        = new TextParser("libsyn\\.com/embed/episode/id/",
                         "\\d+",
                         "[^0-9]",
                         s_sourceName,
                         "Libsyn item id");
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
    private static final Pattern s_quotedTitlePattern = Pattern.compile("[“\"]([^”\"]+)[”\"]");

    /**
     * Constructor
     *
     * @param url URL of the link
     * @param retriever cache data retriever
     * @throws ContentParserException Failure to extract the information
     */
    public InsideJavaPodcastLinkContentParser(final String url,
                                              final CachedSiteDataRetriever retriever) throws ContentParserException {
        super(url, retriever);

        SiteSlurper slurper = new SiteSlurper(getRetriever(), url);
        String data = slurper.getContent();

        // old URL format (https://inside.java/YYYY/MM/DD/podcast-NNN/) displays a redirection page
        final Optional<String> redirectedUrl = s_redirectParser.extractOptional(data);
        if (redirectedUrl.isPresent()) {
            slurper = new SiteSlurper(getRetriever(), redirectedUrl.get());
            data = slurper.getContent();
            _linkUrl = redirectedUrl.get();
        } else {
            _linkUrl = url;
        }

        _title = HtmlHelper.cleanContent(s_titleParser.extract(data));

        final Matcher bylineMatcher = s_bylinePattern.matcher(data);
        if (!bylineMatcher.find()) {
            throw new ContentParserException("Failed to find byline in " + s_sourceName);
        }
        _authors = new ArrayList<>(LinkContentParserUtils.getAuthors(HtmlHelper.cleanContent(bylineMatcher.group(1))));
        _publicationDate = Optional.of(LocalDate.parse(bylineMatcher.group(2), s_dateFormatter));

        final SiteSlurper rssSlurper = new SiteSlurper(getRetriever(), s_rssFeedUrl);
        _duration = Optional.of(extractDuration(rssSlurper.getContent(),
                                                s_libsynIdParser.extractOptional(data),
                                                _title));

        final Optional<String> embeddedVideoId = s_youtubeLinkParser.extractOptional(data);
        Optional<String> youtubeLink = embeddedVideoId.map(s -> "https://www.youtube.com/watch?v=" + s);
        if (youtubeLink.isEmpty()) {
            // the video is not embedded in some episodes, search for it on YouTube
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
        return url.matches("https://inside\\.java/(podcast/\\d+|\\d{4}/\\d{2}/\\d{2}/podcast-\\d+)/?");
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
        return new LinkFormat[] { LinkFormat.MP3 };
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
    public Optional<Duration> getDuration() {
        return _duration;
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
                                                                 _linkUrl,
                                                                 Optional.empty(),
                                                                 Optional.empty(),
                                                                 getFormats(),
                                                                 new Locale[] { _language },
                                                                 _duration,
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

    private static Duration extractDuration(final String feedData,
                                            final Optional<String> itemId,
                                            final String title) throws ContentParserException {
        final Document document = parseXml(feedData);
        final NodeList items = document.getElementsByTagName("item");
        for (int i = 0; i < items.getLength(); i++) {
            final Element item = (Element)items.item(i);
            final boolean matches = itemId.isPresent() ? itemId.get().equals(getChildText(item, "libsyn:item-id"))
                                                       : titleMatches(getChildText(item, "title"), title);
            if (matches) {
                final String duration = getChildText(item, "itunes:duration");
                if (duration == null) {
                    throw new ContentParserException("Failed to find duration in Inside Java Podcast RSS feed item");
                }
                return parseDuration(duration);
            }
        }
        throw new ContentParserException("Failed to find episode in Inside Java Podcast RSS feed");
    }

    private static boolean titleMatches(final String firstTitle,
                                        final String secondTitle) {
        if (firstTitle == null) {
            return false;
        }
        final String t1 = normalizeTitle(firstTitle);
        final String t2 = normalizeTitle(secondTitle);
        return t1.contains(t2) || t2.contains(t1);
    }

    private static String normalizeTitle(final String title) {
        String t = title.replaceAll("^Episode\\s+\\d+\\s*", "");
        final Matcher matcher = s_quotedTitlePattern.matcher(t);
        if (matcher.find()) {
            t = matcher.group(1);
        }
        return t.replace('’', '\'')
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ENGLISH);
    }

    private static String getChildText(final Element element,
                                       final String tagName) {
        final NodeList nodes = element.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        return nodes.item(0).getTextContent().trim();
    }

    private static Duration parseDuration(final String duration) throws ContentParserException {
        final String[] parts = duration.split(":");
        try {
            if (parts.length == 3) {
                return Duration.ofHours(Long.parseLong(parts[0]))
                               .plusMinutes(Long.parseLong(parts[1]))
                               .plusSeconds(Long.parseLong(parts[2]));
            }
            if (parts.length == 2) {
                return Duration.ofMinutes(Long.parseLong(parts[0]))
                               .plusSeconds(Long.parseLong(parts[1]));
            }
            if (parts.length == 1) {
                return Duration.ofSeconds(Long.parseLong(parts[0]));
            }
        } catch (final NumberFormatException e) {
            throw new ContentParserException("Invalid duration in Inside Java Podcast RSS feed", e);
        }
        throw new ContentParserException("Invalid duration in Inside Java Podcast RSS feed");
    }

    private static Document parseXml(final String data) throws ContentParserException {
        try {
            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            final DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(new InputSource(new StringReader(data)));
        } catch (final ParserConfigurationException | SAXException | IOException e) {
            throw new ContentParserException("Failed to parse Inside Java Podcast RSS feed", e);
        }
    }
}

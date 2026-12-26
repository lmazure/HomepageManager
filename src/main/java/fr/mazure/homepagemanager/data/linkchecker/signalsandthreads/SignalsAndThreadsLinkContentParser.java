package fr.mazure.homepagemanager.data.linkchecker.signalsandthreads;

import java.io.IOException;
import java.io.StringReader;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Month;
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
import fr.mazure.homepagemanager.data.knowledge.WellKnownAuthors;
import fr.mazure.homepagemanager.data.linkchecker.ContentParserException;
import fr.mazure.homepagemanager.data.linkchecker.ExtractedLinkData;
import fr.mazure.homepagemanager.data.linkchecker.LinkContentParserUtils;
import fr.mazure.homepagemanager.data.linkchecker.LinkDataExtractor;
import fr.mazure.homepagemanager.data.linkchecker.TextParser;
import fr.mazure.homepagemanager.utils.DateTimeHelper;
import fr.mazure.homepagemanager.utils.internet.HtmlHelper;
import fr.mazure.homepagemanager.utils.internet.UrlHelper;
import fr.mazure.homepagemanager.utils.internet.YouTubeHelper;
import fr.mazure.homepagemanager.utils.xmlparsing.AuthorData;
import fr.mazure.homepagemanager.utils.xmlparsing.LinkFormat;

/**
 * Data extractor for Signals and Threads
 */
public class SignalsAndThreadsLinkContentParser extends LinkDataExtractor {

    private static final String s_sourceName = "Signals and Threads";
    private static final String s_rssFeedUrl = "https://feeds.simplecast.com/L9810DOa";

    private final String _title;
    private final Optional<TemporalAccessor> _creationDate;
    private final Optional<TemporalAccessor> _publicationDate;
    private final Optional<Duration> _duration;
    private final List<AuthorData> _authors;
    private final Optional<ExtractedLinkData> _otherLink;
    private final List<ExtractedLinkData> _links;
    private final Locale _language;

    private static final TextParser s_titleParser
        = new TextParser("<div class=\"podcast-info[^\"]*\">\\s*<h1>",
                         "</h1>",
                         s_sourceName,
                         "title");
    private static final TextParser s_guestsParser
        = new TextParser("<h4[^>]*>with\\s+",
                         "</h4>",
                         s_sourceName,
                         "guests");
    private static final TextParser s_youtubeLinkParser
        = new TextParser("<iframe[^>]+src=\"https://www\\.youtube(?:-nocookie)?\\.com/embed/",
                         "[A-Za-z0-9_-]+",
                         "[?\"]",
                         s_sourceName,
                         "YouTube link");
    private static final Pattern s_episodeAndDatePattern
        = Pattern.compile("<h5[^>]*class=\"season-episode-section\"[^>]*>\\s*(?:Episode\\s+(\\d+)\\s*&nbsp;&nbsp;\\|&nbsp;&nbsp;\\s*)?([A-Za-z]+)\\s+(\\d+)(?:st|nd|rd|th),\\s+(\\d{4})\\s*</h5>");

    /**
     * Constructor
     *
     * @param url URL of the link
     * @param retriever cache data retriever
     * @throws ContentParserException Failure to extract the information
     */
    public SignalsAndThreadsLinkContentParser(final String url,
                                              final CachedSiteDataRetriever retriever) throws ContentParserException {
        super(url, retriever);

        final SiteSlurper slurper = new SiteSlurper(getRetriever(), url);
        final String data = slurper.getContent();

        _title = HtmlHelper.cleanContent(s_titleParser.extract(data));

        final Matcher matcher = s_episodeAndDatePattern.matcher(data);
        if (!matcher.find()) {
            throw new ContentParserException("Failed to find episode number and publication date in " + s_sourceName);
        }
        final Optional<Integer> episodeNumber = Optional.ofNullable(matcher.group(1)).map(Integer::valueOf);
        final Month month = Month.valueOf(matcher.group(2).toUpperCase(Locale.ROOT));
        _publicationDate = Optional.of(LocalDate.of(Integer.parseInt(matcher.group(4)),
                                                    month,
                                                    Integer.parseInt(matcher.group(3))));

        final String guests = HtmlHelper.cleanContent(s_guestsParser.extract(data));
        _authors = new ArrayList<>(LinkContentParserUtils.getAuthors(guests));
        final int ronIndex = _authors.indexOf(WellKnownAuthors.buildAuthor("Ron", "Minsky"));
        if (ronIndex >= 0) {
            // remove Ron Minsky, so to replace it with Yaron Minsky
            _authors.remove(ronIndex);
        }
        if (!_authors.contains(WellKnownAuthors.YARON_MINSKY)) {
            _authors.add(WellKnownAuthors.YARON_MINSKY);
        }

        final SiteSlurper rssSlurper = new SiteSlurper(getRetriever(), s_rssFeedUrl);
        _duration = Optional.of(extractDuration(rssSlurper.getContent(), episodeNumber, _title));

        final Optional<String> embeddedVideoId = s_youtubeLinkParser.extractOptional(data);
        Optional<String> youtubeLink = embeddedVideoId.map(s -> "https://www.youtube.com/watch?v=" + s);
        if (youtubeLink.isEmpty()) {
            // the video is not embedded in older episodes, search for it on YouTube
            youtubeLink = YouTubeHelper.getVideoURL("Jane Street", _title + " with " + guests, getRetriever());
        }
        Optional<ExtractedLinkData> otherLink = getOtherLinkFromYouTube(youtubeLink);
        if (embeddedVideoId.isEmpty() &&
            otherLink.isPresent() &&
            !videoTitleMatches(otherLink.get().title(), _title)) {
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
        return UrlHelper.hasPrefix(url, "https://signalsandthreads.com/");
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
                                                                 getUrl(),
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
                                            final Optional<Integer> episodeNumber,
                                            final String title) throws ContentParserException {
        final Document document = parseXml(feedData);
        final NodeList items = document.getElementsByTagName("item");
        for (int i = 0; i < items.getLength(); i++) {
            final Element item = (Element)items.item(i);
            final boolean matches = episodeNumber.isPresent() ? matchesEpisodeNumber(item, episodeNumber.get().intValue())
                                                              : matchesTitle(item, title);
            if (matches) {
                final String duration = getChildText(item, "itunes:duration");
                if (duration == null) {
                    throw new ContentParserException("Failed to find duration in Signals and Threads RSS feed item");
                }
                return parseDuration(duration);
            }
        }
        throw new ContentParserException("Failed to find episode in Signals and Threads RSS feed");
    }

    private static boolean matchesEpisodeNumber(final Element item,
                                                final int episodeNumber) {
        final String episode = getChildText(item, "itunes:episode");
        return (episode != null) && (Integer.toString(episodeNumber).equals(episode));
    }

    private static boolean matchesTitle(final Element item,
                                        final String title) {
        final String itemTitle = getChildText(item, "title");
        return (itemTitle != null) && normalizeTitle(itemTitle).equals(normalizeTitle(title));
    }

    private static String normalizeTitle(final String title) {
        return title.replace("&", "and")
                    .replaceAll("’", "'")
                    .replaceAll("\\s+", " ")
                    .trim()
                    .toLowerCase(Locale.ENGLISH);
    }

    private static boolean videoTitleMatches(final String videoTitle,
                                             final String episodeTitle) {
        return normalizeTitle(videoTitle).contains(normalizeTitle(episodeTitle));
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
            throw new ContentParserException("Invalid duration in Signals and Threads RSS feed", e);
        }
        throw new ContentParserException("Invalid duration in Signals and Threads RSS feed");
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
            throw new ContentParserException("Failed to parse Signals and Threads RSS feed", e);
        }
    }
}

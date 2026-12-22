package fr.mazure.homepagemanager.data.linkchecker.signalsandthreads;

import java.util.Optional;

import fr.mazure.homepagemanager.data.dataretriever.CachedSiteDataRetriever;
import fr.mazure.homepagemanager.data.linkchecker.ExtractorBasedLinkContentChecker;
import fr.mazure.homepagemanager.utils.xmlparsing.ArticleData;
import fr.mazure.homepagemanager.utils.xmlparsing.LinkData;

/**
 * Check data of a Signals and Threads link
 */
public class SignalsAndThreadsLinkContentChecker extends ExtractorBasedLinkContentChecker {

    /**
     * @param url URL of the link to check
     * @param linkData expected link data
     * @param articleData expected article data
     * @param retriever site data retriever
     */
    public SignalsAndThreadsLinkContentChecker(final String url,
                                               final LinkData linkData,
                                               final Optional<ArticleData> articleData,
                                               final CachedSiteDataRetriever retriever) {
        super(url, linkData, articleData, (LinkDataExtractorBuilder)SignalsAndThreadsLinkContentParser::new, retriever);
    }

    /**
     * Determine if the link is managed
     *
     * @param url link
     * @return true if the link is managed
     */
    public static boolean isUrlManaged(final String url) {
        return SignalsAndThreadsLinkContentParser.isUrlManaged(url);
    }
}

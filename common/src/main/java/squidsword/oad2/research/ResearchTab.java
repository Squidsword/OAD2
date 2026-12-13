package squidsword.oad2.research;

import squidsword.oad2.Oad2Tier;

/** A tab along the top of the Research Table. Ore tabs hold Diamond's lore, Diamond being null, or a tier's research. */
sealed interface ResearchTab {

    ResearchTab OVERVIEW = Page.OVERVIEW;
    ResearchTab SINGULARITY = Page.SINGULARITY;
    /** A tab teasing the next undiscovered tier: a sneak peek on hover, a preview of its Signatures when opened. */
    ResearchTab TEASER = Page.TEASER;
    ResearchTab STATS = Page.STATS;
    /** The Discover tab's guide. It has no tab of its own. */
    ResearchTab QUICKSTART = Page.QUICKSTART;
    ResearchTab DIAMOND = new Ore(null);

    enum Page implements ResearchTab {
        OVERVIEW, SINGULARITY, TEASER, STATS, QUICKSTART
    }

    record Ore(Oad2Tier tier) implements ResearchTab {
    }
}

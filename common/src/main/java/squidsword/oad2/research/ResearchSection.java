package squidsword.oad2.research;

import net.minecraft.network.chat.Component;

public enum ResearchSection {
    DISCOVERY("discovery"),
    SIGNATURE("signature"),
    WORKMANSHIP("workmanship"),
    RESILIENCE("resilience"),
    GATHERING("gathering");

    private final String id;

    ResearchSection(String id) {
        this.id = id;
    }

    public Component displayName() {
        return Component.translatable("research.oad2.section." + id);
    }
}

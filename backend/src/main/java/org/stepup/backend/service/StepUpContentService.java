package org.stepup.backend.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.stepup.backend.model.ContactRequest;
import org.stepup.backend.model.ContactResponse;
import org.stepup.backend.model.HighlightItem;
import org.stepup.backend.model.ImpactStats;
import org.stepup.backend.model.NgoProfile;
import org.stepup.backend.model.ProgramItem;
import org.stepup.backend.model.SiteContent;
import org.stepup.backend.model.SocialContentItem;
import org.stepup.backend.model.SocialLinks;
import org.stepup.backend.persistence.SiteContentDocument;
import org.stepup.backend.persistence.SiteContentRepository;

import jakarta.annotation.PostConstruct;

@Service
public class StepUpContentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StepUpContentService.class);
    private static final short CONTENT_ID = 1;

    private static final NgoProfile PROFILE = new NgoProfile(
        "Step Up Foundation",
        "Healthier adolescents. Stronger communities.",
        "Improving the emotional and physical health of adolescents and equipping "
            + "them with practical life skills to become leaders of change.",
        "Pune, Maharashtra, India",
        "+91 98237 23451",
        "contact@stepupfoundation.org",
        "http://www.stepup-foundation.org/contact_us",
        new SocialLinks(
            "https://www.facebook.com/stepupfoundation2010/",
            "https://www.instagram.com/step.up_foundation/"
        ),
        new ImpactStats("20+", "1,500+", "60+"),
        List.of(
            "School partnerships for adolescent wellbeing",
            "Emotional and physical health education",
            "Life-skill and leadership readiness",
            "Community-based training for women and youth"
        )
    );

    private static final List<ProgramItem> PROGRAMS = List.of(
        new ProgramItem(
            "school-health",
            "School Health Sessions",
            "Middle and high-school adolescents",
            "Structured school workshops focused on emotional wellness, healthy habits, "
                + "and confidence building.",
            "Students gain practical tools to manage stress, peer pressure, and daily health choices."
        ),
        new ProgramItem(
            "youth-leadership",
            "Youth Leadership Labs",
            "Teenage change-makers",
            "Activity-based learning modules that improve communication, teamwork, and "
                + "community responsibility.",
            "Participants are better equipped to lead peer groups and contribute positively in school and neighborhoods."
        ),
        new ProgramItem(
            "community-training",
            "Community Skill Training",
            "Women and families in local communities",
            "Hands-on training initiatives that connect wellbeing with practical livelihood-oriented skills.",
            "Families build confidence, self-reliance, and stronger support systems at the community level."
        )
    );

    private static final List<HighlightItem> HIGHLIGHTS = List.of(
        new HighlightItem(
            "March 2024",
            "Adolescent Health Education at S P College",
            "A focused awareness session on adolescent emotional and physical health with student participation."
        ),
        new HighlightItem(
            "Ongoing",
            "School Outreach in Pune",
            "Regular collaboration with schools to deliver preventive and supportive health education programs."
        ),
        new HighlightItem(
            "Ongoing",
            "Community Empowerment Activities",
            "Programs designed to support women, youth, and families through practical training and wellbeing support."
        )
    );

    private static final List<SocialContentItem> SOCIAL_CONTENT = List.of(
        new SocialContentItem(
            "fb-photo-809497381221662",
            "facebook",
            "image",
            "School Outreach Photo Update",
            "Photo update from school outreach activities posted on the Step Up Foundation Facebook page.",
            "https://www.facebook.com/photo/?fbid=809497381221662&set=pcb.809497554554978",
            facebookPostEmbed("https://www.facebook.com/photo/?fbid=809497381221662&set=pcb.809497554554978"),
            null,
            "2024-03"
        ),
        new SocialContentItem(
            "fb-photo-809497494554984",
            "facebook",
            "image",
            "Community Event Photo Album 2",
            "More field activity snapshots shared publicly by Step Up Foundation.",
            "https://www.facebook.com/photo/?fbid=809497494554984&set=pcb.809497554554978",
            facebookPostEmbed("https://www.facebook.com/photo/?fbid=809497494554984&set=pcb.809497554554978"),
            null,
            "2024-03"
        ),
        new SocialContentItem(
            "fb-photo-809497527888314",
            "facebook",
            "image",
            "Community Event Photo Album 3",
            "Album image from school and community engagement activities.",
            "https://www.facebook.com/photo/?fbid=809497527888314&set=pcb.809497554554978",
            facebookPostEmbed("https://www.facebook.com/photo/?fbid=809497527888314&set=pcb.809497554554978"),
            null,
            "2024-03"
        ),
        new SocialContentItem(
            "fb-reel-647840113625751",
            "facebook",
            "video",
            "Facebook Reel Update",
            "Recent video reel from Step Up Foundation's Facebook reel stream.",
            "https://www.facebook.com/reel/647840113625751/?s=fb_shorts_profile&stack_idx=0",
            facebookVideoEmbed("https://www.facebook.com/reel/647840113625751/?s=fb_shorts_profile&stack_idx=0"),
            null,
            "2024"
        ),
        new SocialContentItem(
            "fb-reel-423981492569013",
            "facebook",
            "video",
            "Youth Awareness Reel",
            "Additional Facebook reel content from Step Up Foundation's public page.",
            "https://www.facebook.com/reel/423981492569013/?s=fb_shorts_profile&stack_idx=0",
            facebookVideoEmbed("https://www.facebook.com/reel/423981492569013/?s=fb_shorts_profile&stack_idx=0"),
            null,
            "2024"
        ),
        new SocialContentItem(
            "fb-reel-545675523589599",
            "facebook",
            "video",
            "Wellbeing Activity Reel",
            "Facebook reel from Step Up Foundation's short-form video collection.",
            "https://www.facebook.com/reel/545675523589599/?s=fb_shorts_profile&stack_idx=0",
            facebookVideoEmbed("https://www.facebook.com/reel/545675523589599/?s=fb_shorts_profile&stack_idx=0"),
            null,
            "2024"
        ),
        new SocialContentItem(
            "fb-reel-413411100162302",
            "facebook",
            "video",
            "Youth Program Reel",
            "Another reel highlight from Step Up Foundation's awareness and engagement activities.",
            "https://www.facebook.com/reel/413411100162302/?s=fb_shorts_profile&stack_idx=0",
            facebookVideoEmbed("https://www.facebook.com/reel/413411100162302/?s=fb_shorts_profile&stack_idx=0"),
            null,
            "2024"
        ),
        new SocialContentItem(
            "fb-reel-2901102706874874",
            "facebook",
            "video",
            "Community Impact Reel",
            "Public Facebook reel reflecting impact-focused community interaction.",
            "https://www.facebook.com/reel/2901102706874874/?s=fb_shorts_profile&stack_idx=0",
            facebookVideoEmbed("https://www.facebook.com/reel/2901102706874874/?s=fb_shorts_profile&stack_idx=0"),
            null,
            "2024"
        ),
        new SocialContentItem(
            "fb-shared-yt-89bB4eBoKc",
            "facebook",
            "video",
            "YouTube Video Shared via Facebook",
            "Video link shared on the Step Up Foundation Facebook page.",
            "https://youtu.be/-89bB4eBoKc?si=9erMh0Ajx07_hIke",
            "https://www.youtube.com/embed/-89bB4eBoKc?si=9erMh0Ajx07_hIke",
            null,
            "2026"
        ),
        new SocialContentItem(
            "fb-shared-yt-SM9hnP7qkuc",
            "facebook",
            "video",
            "YouTube Awareness Clip Shared via Facebook",
            "Second YouTube clip shared from the NGO Facebook feed.",
            "https://youtu.be/SM9hnP7qkuc",
            "https://www.youtube.com/embed/SM9hnP7qkuc",
            null,
            "2026"
        ),
        new SocialContentItem(
            "ig-bio-focus",
            "instagram",
            "text",
            "Instagram Mission Snapshot",
            "Mental illness can affect physical health, education, employment, and relationships. "
                + "StepUp Foundation is working towards improving mental and physical health of teenagers.",
            "https://www.instagram.com/step.up_foundation/",
            null,
            null,
            "2026"
        ),
        new SocialContentItem(
            "ig-photo-preview-1",
            "instagram",
            "image",
            "Instagram Photo Preview",
            "Publicly indexed preview from the Step Up Foundation Instagram profile.",
            "https://www.instagram.com/step.up_foundation/",
            null,
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRa6HvnCQHpjCms7Mi6s0Asj9-QsJB8tPdKkePQuBgptXZctFr3BLQyi-9sPQ&s",
            "2026"
        ),
        new SocialContentItem(
            "ig-photo-preview-2",
            "instagram",
            "image",
            "Instagram Photo Preview 2",
            "Additional public preview image indexed from the Instagram profile.",
            "https://www.instagram.com/step.up_foundation/",
            null,
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRrcjEQo8MrbXeYyUDXOLNv2qkkcsRWzQc9jZ3fTPLtPRI0vI8yeswf72tsig&s",
            "2026"
        ),
        new SocialContentItem(
            "ig-photo-preview-3",
            "instagram",
            "image",
            "Instagram Photo Preview 3",
            "Public image preview surfaced for Step Up Foundation on Instagram.",
            "https://www.instagram.com/step.up_foundation/",
            null,
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTEJ8GSEE0EZMNA5fB7hRXYz02drHLJUOVYw8jihMKAKj0ObdjhJi2A7TJ3ig&s",
            "2026"
        ),
        new SocialContentItem(
            "ig-reels-hub",
            "instagram",
            "video",
            "Instagram Reels Hub",
            "Watch short video updates from Step Up Foundation reels.",
            "https://www.instagram.com/step.up_foundation/reels/",
            null,
            null,
            "2026"
        )
    );

    private final SiteContentRepository siteContentRepository;
    private final ObjectMapper objectMapper;

    public StepUpContentService(SiteContentRepository siteContentRepository, ObjectMapper objectMapper) {
        this.siteContentRepository = siteContentRepository;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    @Transactional
    void initializeContent() {
        if (siteContentRepository.existsById(CONTENT_ID)) {
            return;
        }

        SiteContent initialContent = new SiteContent(PROFILE, PROGRAMS, HIGHLIGHTS, SOCIAL_CONTENT);
        siteContentRepository.save(new SiteContentDocument(
            CONTENT_ID,
            serialize(initialContent),
            "system-seed"
        ));
        LOGGER.info("Seeded initial site content");
    }

    @Transactional(readOnly = true)
    public SiteContent getSiteContent() {
        SiteContentDocument document = siteContentRepository.findById(CONTENT_ID)
            .orElseThrow(() -> new IllegalStateException("Site content has not been initialized"));
        return deserialize(document.getContentJson());
    }

    public NgoProfile getProfile() {
        return getSiteContent().profile();
    }

    public List<ProgramItem> getPrograms() {
        return getSiteContent().programs();
    }

    public List<HighlightItem> getHighlights() {
        return getSiteContent().highlights();
    }

    public List<SocialContentItem> getSocialContent() {
        return getSiteContent().socialContent();
    }

    @Transactional
    public SiteContent updateSiteContent(SiteContent content, String username) {
        SiteContentDocument document = siteContentRepository.findById(CONTENT_ID)
            .orElseThrow(() -> new IllegalStateException("Site content has not been initialized"));
        document.update(serialize(content), username);
        siteContentRepository.save(document);
        return content;
    }

    public ContactResponse submitContact(ContactRequest request) {
        String referenceId = "SUF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        LOGGER.info(
            "New contact inquiry received. refId={}, hasPhone={}",
            referenceId,
            request.phone() != null && !request.phone().isBlank()
        );

        return new ContactResponse(
            referenceId,
            "Thank you for reaching out to Step Up Foundation. Our team will connect with you shortly.",
            LocalDate.now().plusDays(2).toString()
        );
    }

    private static String facebookPostEmbed(String postUrl) {
        return "https://www.facebook.com/plugins/post.php?href="
            + URLEncoder.encode(postUrl, StandardCharsets.UTF_8)
            + "&show_text=false&width=500";
    }

    private static String facebookVideoEmbed(String postUrl) {
        return "https://www.facebook.com/plugins/video.php?href="
            + URLEncoder.encode(postUrl, StandardCharsets.UTF_8)
            + "&show_text=false&width=500";
    }

    private String serialize(SiteContent content) {
        try {
            return objectMapper.writeValueAsString(content);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize site content", exception);
        }
    }

    private SiteContent deserialize(String contentJson) {
        try {
            return objectMapper.readValue(contentJson, SiteContent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Stored site content is invalid", exception);
        }
    }
}

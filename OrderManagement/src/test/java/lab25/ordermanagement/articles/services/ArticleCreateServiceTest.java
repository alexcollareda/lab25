package lab25.ordermanagement.articles.services;

import lab25.ordermanagement.articles.dto.ArticleCreateDTO;
import lab25.ordermanagement.articles.dto.ArticleDTO;
import lab25.ordermanagement.articles.enums.ArticleType;
import lab25.ordermanagement.articles.mapper.ArticleMapper;
import lab25.ordermanagement.articles.models.ArticleEntity;
import lab25.ordermanagement.articles.policies.ArticlePolicy;
import lab25.ordermanagement.articles.repositories.ArticleRepository;
import lab25.ordermanagement.config.BaseTest;
import lab25.ordermanagement.config.ServiceTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;

import static org.junit.jupiter.api.Assertions.*;

@ServiceTest
@ExtendWith(MockitoExtension.class)
public class ArticleCreateServiceTest extends BaseTest {

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ArticleMapper articleMapper;

    private ArticlePolicy articlePolicy = new ArticlePolicy();

    private ArticleCreateService articleCreateService;

    @BeforeEach
    void setUp() {
        articleCreateService = new ArticleCreateService(articleRepository, articleMapper, articlePolicy);
    }

    @AfterEach
    void tearDown() {
        articleRepository.deleteAll();
        SecurityContextHolder.getContext().setAuthentication(null);
    }

    @Test
    void createArticle_throwsExceptionWhenUserIsNotLoggedIn() {
        ArticleCreateDTO createDTO = new ArticleCreateDTO(
                ArticleType.DIGITAL_PRODUCT,
                "Article 1",
                "99999",
                "new description"
        );

        assertThrows(AccessDeniedException.class, () -> {
            articleCreateService.createArticle(createDTO);
        });

        assertEquals(0, articleRepository.count());
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void createArticle_throwsExceptionWhenUserIsNotAllowed() {
        ArticleCreateDTO createDTO = new ArticleCreateDTO(
                ArticleType.DIGITAL_PRODUCT,
                "Article 1",
                "99999",
                "new description"
        );

        assertThrows(AccessDeniedException.class, () -> {
            articleCreateService.createArticle(createDTO);
        });

        assertEquals(0, articleRepository.count());
    }

    @Nested
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    class whenUserHasAdminPermission {

        @Test
        void createArticle_createsArticle() {
            ArticleCreateDTO createDTO = new ArticleCreateDTO(
                    ArticleType.DIGITAL_PRODUCT,
                    "Article 1",
                    "99999",
                    "new description"
            );

            ArticleDTO result = articleCreateService.createArticle(createDTO);

            assertNotNull(result.id());
            assertEquals(ArticleType.DIGITAL_PRODUCT, result.type());
            assertEquals("Article 1", result.name());
            assertEquals("99999", result.articleNumber());
            assertEquals("new description", result.description());

            ArticleEntity article = articleRepository.findById(result.id()).orElseThrow();

            assertEquals(ArticleType.DIGITAL_PRODUCT, article.getArticleType());
            assertEquals("Article 1", article.getName());
            assertEquals("99999", article.getArticleNumber());
            assertEquals("new description", article.getDescription());
        }
    }
}

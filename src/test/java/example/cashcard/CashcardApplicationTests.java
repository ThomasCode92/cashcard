package example.cashcard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import org.junit.jupiter.api.ClassOrderer.ClassName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.net.URI;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
@TestClassOrder(ClassName.class)
class CashcardApplicationTests {

    @Autowired
    RestTestClient restClient;

    @Nested
    class GetCashCardById {

        @Test
        void shouldReturnACashCardWhenDataIsSaved() {
            var response = restClient
                    .get()
                    .uri("/cashcards/{id}", "99")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isOk();
            response.expectBody(CashCard.class).value(cashCard -> {
                assertThat(cashCard).isNotNull();
                assertThat(cashCard.id()).isEqualTo(99);
                assertThat(cashCard.amount()).isEqualTo(123.45);
            });
        }

        @Test
        void shouldNotReturnACashCardWithAnUnknownId() {
            var response = restClient
                    .get()
                    .uri("/cashcards/1000")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isNotFound();
            response.expectBody().isEmpty();
        }

        @ParameterizedTest(name = "{0} / {1} should be unauthorized")
        @CsvSource({"BAD-USER, abc123", "sarah1,   BAD-PASSWORD", "BAD-USER, BAD-PASSWORD"})
        void shouldNotReturnACashCardWhenUsingBadCredentials(String username, String password) {
            var response = restClient
                    .get()
                    .uri("/cashcards/99")
                    .headers(headers -> headers.setBasicAuth(username, password))
                    .exchange();

            response.expectStatus().isUnauthorized();
        }

        @Test
        void shouldRejectUsersWhoAreNotCardOwners() {
            var response = restClient
                    .get()
                    .uri("/cashcards/99")
                    .headers(headers -> headers.setBasicAuth("hank-owns-no-cards", "qrs456"))
                    .exchange();

            response.expectStatus().isForbidden();
        }

        @Test
        void shouldNotAllowAccessToCashCardsTheyDoNotOwn() {
            var response = restClient
                    .get()
                    .uri("/cashcards/102")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isNotFound();
        }
    }

    @Nested
    class CreateCashCard {

        @Test
        @DirtiesContext
        void shouldCreateANewCashCard() {
            var cashcard = new CashCard(null, 250., null);
            var response = restClient
                    .post()
                    .uri("/cashcards")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .body(cashcard)
                    .exchange();

            response.expectStatus().isCreated();
            var locationOfNewCashCard =
                    response.returnResult(Void.class).getResponseHeaders().getLocation();

            validate(locationOfNewCashCard);
        }

        private void validate(URI locationOfNewCashCard) {
            var response = restClient
                    .get()
                    .uri(locationOfNewCashCard)
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isOk();
            response.expectBody(CashCard.class).value(cashCard -> {
                assertThat(cashCard).isNotNull();
                assertThat(cashCard.id()).isNotNull();
                assertThat(cashCard.amount()).isEqualTo(250.);
            });
        }
    }

    @Nested
    class ListAllCashCards {

        @Test
        void shouldReturnAllCashCardsWhenListIsRequested() {
            var response = restClient
                    .get()
                    .uri("/cashcards")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isOk();
            response.expectBody(CashCard[].class).value(cashCards -> {
                assertThat(cashCards).isNotNull();
                assertThat(cashCards.length).isEqualTo(3);

                assertThat(cashCards)
                        .extracting(CashCard::id)
                        .containsExactlyInAnyOrder(99L, 100L, 101L);
                assertThat(cashCards)
                        .extracting(CashCard::amount)
                        .containsExactlyInAnyOrder(123.45, 1., 150.);
            });
        }

        @Test
        void shouldReturnAPageOfCashCards() {
            var response = restClient
                    .get()
                    .uri("/cashcards?page=0&size=1")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isOk();
            response.expectBody(CashCard[].class).value(cashCards -> {
                assertThat(cashCards).isNotNull();
                assertThat(cashCards.length).isEqualTo(1);
            });
        }

        @Test
        void shouldReturnASortedPageOfCashCards() {
            var response = restClient
                    .get()
                    .uri("/cashcards?page=0&size=1&sort=amount,desc")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectBody(CashCard[].class).value(cashCards -> {
                assertThat(cashCards).isNotNull();
                assertThat(cashCards.length).isEqualTo(1);
                assertThat(cashCards[0].amount()).isEqualTo(150.);
            });
        }

        @Test
        void shouldReturnASortedPageOfCashCardsWithNoParametersAndUseDefaultValues() {
            var response = restClient
                    .get()
                    .uri("/cashcards")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectBody(CashCard[].class).value(cashCards -> {
                assertThat(cashCards).isNotNull();
                assertThat(cashCards.length).isEqualTo(3);

                assertThat(cashCards)
                        .extracting(CashCard::amount)
                        .containsExactly(1., 123.45, 150.);
            });
        }
    }

    @Nested
    class UpdateCashCard {

        @Test
        @DirtiesContext
        void shouldUpdateAnExistingCashCard() {
            var cashCardUpdate = new CashCard(null, 19.99, null);
            var response = restClient
                    .put()
                    .uri("/cashcards/{id}", "99")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .body(cashCardUpdate)
                    .exchange();

            response.expectStatus().isNoContent();
            validateUpdate();
        }

        private void validateUpdate() {
            var response = restClient
                    .get()
                    .uri("/cashcards/{id}", "99")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectBody(CashCard.class).value(cashCard -> {
                assertThat(cashCard).isNotNull();
                assertThat(cashCard.id()).isEqualTo(99);
                assertThat(cashCard.amount()).isEqualTo(19.99);
            });
        }

        @Test
        void shouldNotUpdateACashCardThatDoesNotExist() {
            var unknownCashCard = new CashCard(null, 19.99, null);
            var response = restClient
                    .put()
                    .uri("/cashcards/{id}", "99999")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .body(unknownCashCard)
                    .exchange();

            response.expectStatus().isNotFound();
        }

        @Test
        void shouldNotUpdateACashCardThatIsOwnedBySomeoneElse() {
            var kumarsCard = new CashCard(null, 333.33, null);
            var response = restClient
                    .put()
                    .uri("/cashcards/{id}", "102")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .body(kumarsCard)
                    .exchange();

            response.expectStatus().isNotFound();
        }
    }

    @Nested
    class DeleteCashCard {

        @Test
        void shouldDeleteAnExistingCashCard() {
            var response = restClient
                    .delete()
                    .uri("/cashcards/{id}", "99")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isNoContent();
            validateDelete();
        }

        private void validateDelete() {
            var response = restClient
                    .get()
                    .uri("/cashcards/{id}", "99")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isNotFound();
        }

        @Test
        void shouldNotDeleteACashCardThatDoesNotExist() {
            var response = restClient
                    .delete()
                    .uri("/cashcards/{id}", "99999")
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isNotFound();
        }

        @Test
        void shouldNotAllowDeletionOfCashCardsTheyDoNotOwn() {
            var response = restClient
                    .delete()
                    .uri("/cashcards/{id}", "102") // Kumar's card
                    .headers(headers -> headers.setBasicAuth("sarah1", "abc123"))
                    .exchange();

            response.expectStatus().isNotFound();
            validateNotDeleted();
        }

        private void validateNotDeleted() {
            var response = restClient
                    .get()
                    .uri("/cashcards/{id}", "102")
                    .headers(headers -> headers.setBasicAuth("kumar2", "xyz789"))
                    .exchange();

            response.expectStatus().isOk();
        }
    }
}

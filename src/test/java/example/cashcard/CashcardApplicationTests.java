package example.cashcard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import org.junit.jupiter.api.ClassOrderer.ClassName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;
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
            var response = restClient.get().uri("/cashcards/{id}", "99").exchange();

            response.expectStatus().isOk();
            response.expectBody(CashCard.class).value(cashCard -> {
                assertThat(cashCard).isNotNull();
                assertThat(cashCard.id()).isEqualTo(99);
                assertThat(cashCard.amount()).isEqualTo(123.45);
            });
        }

        @Test
        void shouldNotReturnACashCardWithAnUnknownId() {
            var response = restClient.get().uri("/cashcards/1000").exchange();

            response.expectStatus().isNotFound();
            response.expectBody().isEmpty();
        }
    }

    @Nested
    class CreateCashCard {

        @Test
        @DirtiesContext
        void shouldCreateANewCashCard() {
            var cashcard = new CashCard(null, 250.);
            var response = restClient.post().uri("/cashcards/").body(cashcard).exchange();

            response.expectStatus().isCreated();
            var locationOfNewCashCard =
                    response.returnResult(Void.class).getResponseHeaders().getLocation();

            validate(locationOfNewCashCard);
        }

        private void validate(URI locationOfNewCashCard) {
            var response = restClient.get().uri(locationOfNewCashCard).exchange();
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
            var response = restClient.get().uri("/cashcards").exchange();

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
            var response = restClient.get().uri("/cashcards?page=0&size=1").exchange();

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
                    .exchange();

            response.expectBody(CashCard[].class).value(cashCards -> {
                assertThat(cashCards).isNotNull();
                assertThat(cashCards.length).isEqualTo(1);
                assertThat(cashCards[0].amount()).isEqualTo(150.);
            });
        }

        @Test
        void shouldReturnASortedPageOfCashCardsWithNoParametersAndUseDefaultValues() {
            var response = restClient.get().uri("/cashcards").exchange();

            response.expectBody(CashCard[].class).value(cashCards -> {
                assertThat(cashCards).isNotNull();
                assertThat(cashCards.length).isEqualTo(3);

                assertThat(cashCards)
                        .extracting(CashCard::amount)
                        .containsExactly(1., 123.45, 150.);
            });
        }
    }
}

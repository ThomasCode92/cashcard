package example.cashcard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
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
}

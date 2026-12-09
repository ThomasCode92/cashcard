package example.cashcard;

import static org.springframework.data.domain.Sort.Direction.ASC;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/cashcards")
class CashCardController {

    private final CashCardRepository cashCardRepository;

    CashCardController(CashCardRepository cashCardRepository) {
        this.cashCardRepository = cashCardRepository;
    }

    @GetMapping("/{requestedId}")
    ResponseEntity<CashCard> findById(@PathVariable Long requestedId) {
        return cashCardRepository
                .findById(requestedId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/")
    ResponseEntity<Void> create(
            @RequestBody CashCard newCashCardRequest, UriComponentsBuilder ucb) {
        var savedCashCard = cashCardRepository.save(newCashCardRequest);
        var locationOfNewCashCard =
                ucb.path("/cashcards/{id}").buildAndExpand(savedCashCard.id()).toUri();

        return ResponseEntity.created(locationOfNewCashCard).build();
    }

    @GetMapping()
    ResponseEntity<Iterable<CashCard>> findAll(Pageable pageable) {
        var page = cashCardRepository.findAll(PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSortOr(Sort.by(ASC, "amount"))));

        return ResponseEntity.ok(page.getContent());
    }
}

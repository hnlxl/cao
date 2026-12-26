package xyz.hnlxl.cao.jpadomainevent.store;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import xyz.hnlxl.cao.domainbase.DomainSupportException;
import xyz.hnlxl.cao.domainbase.SpecialEventForStoring;

/**
 * Service about store event
 * 
 * @author hnlxl at 2021/12/22
 *
 */
public class StoreService {
  private static final String KEY_READ_CONTRACT = "rc";
  private static final String KEY_CONTENT = "c";

  private EventStreamItemRepo repo;
  private JsonMapper jsonMapper;

  /** Constructor. */
  public StoreService(EventStreamItemRepo repo) {
    super();
    this.repo = repo;
    this.jsonMapper = JsonMapper.builder()
        .build();
  }

  /**
   * Store a SpecialEventForStoring.
   */
  public void store(SpecialEventForStoring specialEventForStoring) {
    final String stream = specialEventForStoring.getEventStreamIdentification();
    repo.tryMakeSpecialStreamLock(stream);


    EventStreamItem entity = new EventStreamItem();
    entity.setStream(stream);

    entity.setSequence(repo.findMaxSequenceOfStream(stream) + 1);

    List<?> packagedEvents = specialEventForStoring.getOriginalEvents().stream()
        .map(originalEvent -> {
          Map<String, Object> oneEventElement = new HashMap<>();
          oneEventElement.put(KEY_READ_CONTRACT, originalEvent.getClass().getName());
          oneEventElement.put(KEY_CONTENT, originalEvent);
          return oneEventElement;
        }).collect(Collectors.toList());
    String eventsJson = "";
    try {
      eventsJson = jsonMapper.writeValueAsString(packagedEvents);
    } catch (JacksonException e) {
      throw new DomainSupportException("Can't serialize event when storing", e);
    }
    entity.setEvents(eventsJson);


    repo.save(entity);
    repo.markReleaseSpecialStreamLock(stream);
  }
}

package xyz.hnlxl.cao.autoconfigure.jpadomainevent;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import xyz.hnlxl.cao.domainbase.SpecialEventForStoring;
import xyz.hnlxl.cao.jpadomainevent.store.EventStreamItem;
import xyz.hnlxl.cao.jpadomainevent.store.StoreService;

/**
 * Event Listener's AutoConfiguration
 * 
 * @author hnlxl at 2022/01/18
 *
 */
@AutoConfiguration
@ConditionalOnClass(EventStreamItem.class)
@AutoConfigureAfter(JpaDomainEventSupportBeanAutoConfiguration.class)
public class JpaDomainEventSupportListenerAutoConfiguration {
  private final StoreService storeService;

  JpaDomainEventSupportListenerAutoConfiguration(StoreService storeService) {
    this.storeService = storeService;
  }

  @TransactionalEventListener(fallbackExecution = true, phase = TransactionPhase.BEFORE_COMMIT)
  public void listenSpecialEventForStoring(SpecialEventForStoring event) {
    storeService.store(event);
  }

}

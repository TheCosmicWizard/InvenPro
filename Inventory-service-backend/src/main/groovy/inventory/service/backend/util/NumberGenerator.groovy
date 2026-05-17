package inventory.service.backend.util

import org.springframework.stereotype.Component

import java.text.SimpleDateFormat
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * NumberGenerator — thread-safe sequential reference number generator.
 * Registered as a Spring bean via resources.groovy.
 */
@Component
class NumberGenerator {

    // ConcurrentHashMap + AtomicInteger for thread safety
    private static final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>()

    String generateInwardNumber()        { generate('MIN') }
    String generatePONumber()            { generate('PO') }
    String generatePRNumber()            { generate('PR') }
    String generateQuotationNumber()     { generate('QT') }
    String generateInvoiceNumber()       { generate('INV') }
    String generateBillNumber()          { generate('BILL') }
    String generateBudgetCode()          { generate('BDG') }
    String generateAdvanceRequestNumber(){ generate('ADV') }
    String generateMaintenanceNumber()   { generate('MNT') }
    String generateVerificationNumber()  { generate('SV') }
    String generateVendorCode()          { generate('VND') }
    String generateItemCode(String prefix = 'ITEM') { generate(prefix) }

    private String generate(String prefix) {
        String dateStr = new SimpleDateFormat('yyyyMMdd').format(new Date())
        String key = "${prefix}-${dateStr}"
        AtomicInteger counter = counters.computeIfAbsent(key) { new AtomicInteger(0) }
        int seq = counter.incrementAndGet()
        return "${prefix}-${dateStr}-${String.format('%04d', seq)}"
    }
}

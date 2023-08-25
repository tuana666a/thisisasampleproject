package vn.parkngo.cloud.mongodb;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import vn.parkngo.cloud.mongodb.exceptions.SortOperationNotSupported;
import vn.parkngo.cloud.mongodb.exceptions.SortPatternNotMatchException;
import vn.parkngo.cloud.mongodb.requests.SortRequest;

public class SortRequestTests {
    @Test
    public void testAsc() throws SortPatternNotMatchException, SortOperationNotSupported {
        Sort sort = SortRequest.resolve("age=1").toSort();
        Assertions.assertEquals(sort, Sort.by(Sort.Direction.ASC, "age"));
    }

    @Test
    public void testDesc() throws SortPatternNotMatchException, SortOperationNotSupported {
        Sort sort = SortRequest.resolve("age=-1").toSort();
        Assertions.assertEquals(sort, Sort.by(Sort.Direction.DESC, "age"));
    }
}

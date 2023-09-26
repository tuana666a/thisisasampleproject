package vn.parkngo.cloud.backend;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

public class ObjectIdTests {
    @Test
    public void compareToObjectId() {
        ObjectId o1 = new ObjectId("650c76900000000000000000"); // 2023-09-21T17:00:00.000Z
        ObjectId o2 = new ObjectId("632b43100000000000000000"); // 2022-09-21T17:00:00.000Z
        ObjectId o3 = new ObjectId("650c76900000000000000000"); // 2023-09-21T17:00:00.000Z
        Assertions.assertEquals(o1.compareTo(o2), 1);
        Assertions.assertEquals(o2.compareTo(o1), -1);
        Assertions.assertEquals(o1.compareTo(o3), 0);
        Assertions.assertTrue(ObjectIdUtils.gt(o1, o2));
        Assertions.assertTrue(ObjectIdUtils.lt(o2, o1));
        Assertions.assertTrue(ObjectIdUtils.eq(o1, o3));
    }
}

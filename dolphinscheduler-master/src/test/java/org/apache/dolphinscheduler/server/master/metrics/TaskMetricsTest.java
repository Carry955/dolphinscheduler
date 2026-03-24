/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.dolphinscheduler.server.master.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Metrics;

class TaskMetricsTest {

    @Test
    void testIncTaskInstanceByState_validStates() {
        List<String> validStates = Arrays.asList(
                "submit", "timeout", "finish", "failover", "retry", "dispatch", "success", "kill", "fail", "stop");

        for (String state : validStates) {
            Counter counter = Metrics.globalRegistry.find("ds.task.instance.count")
                    .tag("state", state)
                    .counter();
            assertNotNull(counter, "Counter should exist for state: " + state);
            double before = counter.count();
            TaskMetrics.incTaskInstanceByState(state);
            assertEquals(before + 1, counter.count(), 0.001,
                    "Counter should be incremented for state: " + state);
        }
    }

    @Test
    void testIncTaskInstanceByState_invalidState() {
        TaskMetrics.incTaskInstanceByState("nonexistent_state");
        Counter counter = Metrics.globalRegistry.find("ds.task.instance.count")
                .tag("state", "nonexistent_state")
                .counter();
        assertTrue(counter == null || counter.count() == 0,
                "Counter should not exist or be zero for invalid state");
    }

    @Test
    void testIncTaskInstanceByState_multipleIncrements() {
        Counter counter = Metrics.globalRegistry.find("ds.task.instance.count")
                .tag("state", "submit")
                .counter();
        assertNotNull(counter);
        double before = counter.count();

        TaskMetrics.incTaskInstanceByState("submit");
        TaskMetrics.incTaskInstanceByState("submit");
        TaskMetrics.incTaskInstanceByState("submit");

        assertEquals(before + 3, counter.count(), 0.001,
                "Counter should be incremented by 3 after three calls");
    }

    @Test
    void testRegisterTaskPrepared() {
        TaskMetrics.registerTaskPrepared(() -> 5);
        assertNotNull(Metrics.globalRegistry.find("ds.task.prepared").gauge(),
                "Task prepared gauge should be registered");
    }

}

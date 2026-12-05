package com.codurance.training.tasks.domain;

/**
 * Puerto de salida del dominio: el dominio describe lo que hay que mostrar,
 * y la infraestructura decide cómo se presenta.
 */
public interface TaskListing {
    void beginSection(SectionTitle title);

    void task(TaskId id, Description description, Status status, Deadline deadline);

    void endSection();
}

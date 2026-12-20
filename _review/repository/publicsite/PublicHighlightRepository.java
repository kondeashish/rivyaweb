package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.Highlight;
import com.rivya.web.domain.enumeration.HighlightGroup;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicHighlightRepository extends JpaRepository<Highlight, Long> {
    @Query("select h from Highlight h where h.groupName = :group and h.published = true order by h.sortOrder asc nulls last, h.id asc")
    List<Highlight> findPublished(@Param("group") HighlightGroup group);
}

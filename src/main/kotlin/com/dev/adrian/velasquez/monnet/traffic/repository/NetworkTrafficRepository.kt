package com.dev.adrian.velasquez.monnet.traffic.repository

import com.dev.adrian.velasquez.monnet.traffic.entity.NetworkTraffic
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface NetworkTrafficRepository : JpaRepository<NetworkTraffic, Long> {

    fun findAllByOrderByCapturedAtDesc(pageable: Pageable): List<NetworkTraffic>

    fun findBySourceIpOrderByCapturedAtDesc(sourceIp: String, pageable: Pageable): List<NetworkTraffic>

    fun findByCapturedAtAfterOrderByCapturedAtDesc(since: Instant, pageable: Pageable): List<NetworkTraffic>

    @Query(
        """
        select nt.protocol as protocol, count(nt) as connectionCount, sum(nt.byteCount) as totalBytes
        from NetworkTraffic nt
        where nt.capturedAt >= :since
        group by nt.protocol
        order by totalBytes desc
        """
    )
    fun summarizeByProtocolSince(@Param("since") since: Instant): List<ProtocolSummaryRow>
}

/** Interface-based projection for the group-by-protocol summary query above. */
interface ProtocolSummaryRow {
    fun getProtocol(): String
    fun getConnectionCount(): Long
    fun getTotalBytes(): Long
}

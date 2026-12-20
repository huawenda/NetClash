package tunnel

import (
	"sync"

	"cfa/native/app"

	"github.com/metacubex/mihomo/tunnel/statistic"
)

func ResetStatistic() {
	statistic.DefaultManager.ResetStatistic()
}

func Now() (up int64, down int64) {
	return statistic.DefaultManager.Now()
}

func Total() (up int64, down int64) {
	return statistic.DefaultManager.Total()
}

// ConnectionItem is the compact snapshot item sent to the Android UI.
type ConnectionItem struct {
	ID          string   `json:"id"`
	Host        string   `json:"host"`
	Destination string   `json:"destination"`
	Port        int      `json:"port"`
	Network     string   `json:"network"`
	Uid         int      `json:"uid"`
	Package     string   `json:"package"`
	Rule        string   `json:"rule"`
	RulePayload string   `json:"rulePayload"`
	Chains      []string `json:"chains"`
	Upload      int64    `json:"upload"`
	Download    int64    `json:"download"`
	Start       int64    `json:"start"`
}

var uidCache = struct {
	sync.Mutex
	entries map[string]int
}{entries: map[string]int{}}

// resolveUid looks up the owning uid of a TUN connection once and caches it
// for the lifetime of that connection (avoids repeated getConnectionOwnerUid calls).
func resolveUid(id string, tracker *statistic.TrackerInfo) int {
	if tracker.Metadata != nil && tracker.Metadata.Uid != 0 {
		return int(tracker.Metadata.Uid)
	}

	uidCache.Lock()
	if uid, ok := uidCache.entries[id]; ok {
		uidCache.Unlock()
		return uid
	}
	uidCache.Unlock()

	uid := -1
	if m := tracker.Metadata; m != nil && m.RawSrcAddr != nil && m.RawDstAddr != nil {
		if v := app.QuerySocketUid(m.RawSrcAddr, m.RawDstAddr); v >= 0 {
			uid = v
		}
	}

	uidCache.Lock()
	uidCache.entries[id] = uid
	uidCache.Unlock()

	return uid
}

// QueryConnections returns a snapshot of every active TUN connection with the
// fields the Android connection list needs.
func QueryConnections() []ConnectionItem {
	items := make([]ConnectionItem, 0, 32)
	seen := make(map[string]struct{}, 32)

	statistic.DefaultManager.Range(func(c statistic.Tracker) bool {
		info := c.Info()
		if info == nil {
			return true
		}

		id := c.ID()
		seen[id] = struct{}{}

		item := ConnectionItem{
			ID:          id,
			Rule:        info.Rule,
			RulePayload: info.RulePayload,
			Chains:      append([]string(nil), info.Chain...),
			Upload:      info.UploadTotal.Load(),
			Download:    info.DownloadTotal.Load(),
			Start:       info.Start.UnixMilli(),
			Uid:         -1,
		}

		if m := info.Metadata; m != nil {
			item.Host = m.Host
			if item.Host == "" {
				item.Host = m.SniffHost
			}
			if m.DstIP.IsValid() {
				item.Destination = m.DstIP.String()
			}
			item.Port = int(m.DstPort)
			item.Network = m.NetWork.String()
			item.Package = m.Process
			item.Uid = resolveUid(id, info)
			if item.Package == "" && item.Uid >= 0 {
				item.Package = app.QueryAppByUid(item.Uid)
			}
		}

		items = append(items, item)
		return true
	})

	uidCache.Lock()
	for id := range uidCache.entries {
		if _, ok := seen[id]; !ok {
			delete(uidCache.entries, id)
		}
	}
	uidCache.Unlock()

	return items
}

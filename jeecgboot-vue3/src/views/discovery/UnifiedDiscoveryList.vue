<template>
  <div>
    <BasicTable @register="registerTable">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'cover'">
          <img v-if="getCoverUrl(record.resource_isbn)" :src="getCoverUrl(record.resource_isbn)" style="width: 60px; height: auto; border-radius: 4px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);" />
        </template>
        <template v-else-if="column.key === 'computed_title'">
          <div style="white-space: pre-wrap;">{{ record.computed_title }}</div>
        </template>
      </template>
    </BasicTable>
  </div>
</template>

<script lang="ts" name="discovery-unified" setup>
  import { BasicTable } from '/@/components/Table';
  import { columns, searchFormSchema } from './discovery.data';
  import { searchDiscovery } from './discovery.api';
  import { useListPage } from '/@/hooks/system/useListPage';

  const { tableContext } = useListPage({
    tableProps: {
      title: '统一发现结果列表',
      api: searchDiscovery,
      columns: columns,
      formConfig: {
        labelWidth: 120,
        schemas: searchFormSchema,
        autoSubmitOnEnter: true,
      },
      useSearchForm: true,
      showTableSetting: true,
      showIndexColumn: true,
      canResize: false,
      striped: true,
      bordered: true,
      rowSelection: null,
      pagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total) => `共 ${total} 条数据`,
        showSizeChanger: true,
        showQuickJumper: true,
      }
    }
  });

  const [registerTable, { reload }] = tableContext;

  const getCoverUrl = (isbnStr: string) => {
    if (!isbnStr) return '';
    // 如果有多个ISBN，以#分割，取第一个
    const firstIsbn = isbnStr.split('#')[0];
    return `https://bookcovers.cn/index.php?client=fdu&isbn=${firstIsbn}/cover`;
  };
</script>

<style scoped>
</style>
